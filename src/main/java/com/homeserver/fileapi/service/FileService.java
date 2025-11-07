package com.homeserver.fileapi.service;

import com.homeserver.fileapi.dto.FileInfoDto;
import com.homeserver.fileapi.exception.FileOperationException;
import com.homeserver.fileapi.exception.SecurityViolationException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service for managing file operations in the home directory.
 * Includes security checks to prevent path traversal attacks.
 */
@Service
@Slf4j
public class FileService {

    private final Path homeDirectory;

    public FileService(@Value("${file.home-directory}") String homeDirectoryPath) {
        this.homeDirectory = Paths.get(homeDirectoryPath).toAbsolutePath().normalize();
        log.info("FileService initialized with home directory: {}", this.homeDirectory);

        // Ensure home directory exists
        if (!Files.exists(this.homeDirectory)) {
            throw new FileOperationException("Home directory does not exist: " + this.homeDirectory);
        }
    }

    /**
     * Validates and resolves a path to ensure it's within the home directory.
     * Prevents path traversal attacks.
     */
    private Path validateAndResolvePath(String relativePath) {
        try {
            // Remove leading slash if present
            if (relativePath.startsWith("/")) {
                relativePath = relativePath.substring(1);
            }

            Path resolvedPath = homeDirectory.resolve(relativePath).toAbsolutePath().normalize();

            // Ensure the resolved path is within the home directory
            if (!resolvedPath.startsWith(homeDirectory)) {
                throw new SecurityViolationException("Access denied: Path traversal attempt detected");
            }

            return resolvedPath;
        } catch (Exception e) {
            if (e instanceof SecurityViolationException) {
                throw e;
            }
            throw new FileOperationException("Invalid path: " + relativePath, e);
        }
    }

    /**
     * Lists files and directories in the specified path.
     */
    public List<FileInfoDto> listFiles(String path) {
        Path targetPath = validateAndResolvePath(path);

        if (!Files.exists(targetPath)) {
            throw new FileOperationException("Path does not exist: " + path);
        }

        if (!Files.isDirectory(targetPath)) {
            throw new FileOperationException("Path is not a directory: " + path);
        }

        try (Stream<Path> paths = Files.list(targetPath)) {
            return paths
                    .map(this::convertToFileInfo)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new FileOperationException("Failed to list files in: " + path, e);
        }
    }

    /**
     * Gets information about a specific file or directory.
     */
    public FileInfoDto getFileInfo(String path) {
        Path targetPath = validateAndResolvePath(path);

        if (!Files.exists(targetPath)) {
            throw new FileOperationException("File or directory does not exist: " + path);
        }

        return convertToFileInfo(targetPath);
    }

    /**
     * Reads a file and returns it as a Resource for download.
     */
    public Resource readFile(String path) {
        Path targetPath = validateAndResolvePath(path);

        if (!Files.exists(targetPath)) {
            throw new FileOperationException("File does not exist: " + path);
        }

        if (!Files.isRegularFile(targetPath)) {
            throw new FileOperationException("Path is not a file: " + path);
        }

        try {
            Resource resource = new UrlResource(targetPath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new FileOperationException("File is not readable: " + path);
            }
        } catch (IOException e) {
            throw new FileOperationException("Failed to read file: " + path, e);
        }
    }

    /**
     * Reads file content as text.
     */
    public String readFileAsText(String path) {
        Path targetPath = validateAndResolvePath(path);

        if (!Files.exists(targetPath)) {
            throw new FileOperationException("File does not exist: " + path);
        }

        if (!Files.isRegularFile(targetPath)) {
            throw new FileOperationException("Path is not a file: " + path);
        }

        try {
            return Files.readString(targetPath);
        } catch (IOException e) {
            throw new FileOperationException("Failed to read file content: " + path, e);
        }
    }

    /**
     * Uploads a file to the specified path.
     */
    public FileInfoDto uploadFile(String path, MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        Path targetPath = validateAndResolvePath(path);

        // If target is a directory, append the original filename
        if (Files.isDirectory(targetPath)) {
            targetPath = targetPath.resolve(file.getOriginalFilename());
        }

        try {
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            log.info("File uploaded successfully: {}", targetPath);
            return convertToFileInfo(targetPath);
        } catch (IOException e) {
            throw new FileOperationException("Failed to upload file: " + path, e);
        }
    }

    /**
     * Creates a new file with the specified content.
     */
    public FileInfoDto createFile(String path, String content) {
        Path targetPath = validateAndResolvePath(path);

        if (Files.exists(targetPath)) {
            throw new FileOperationException("File already exists: " + path);
        }

        try {
            Files.writeString(targetPath, content != null ? content : "");
            log.info("File created successfully: {}", targetPath);
            return convertToFileInfo(targetPath);
        } catch (IOException e) {
            throw new FileOperationException("Failed to create file: " + path, e);
        }
    }

    /**
     * Creates a new directory.
     */
    public FileInfoDto createDirectory(String path) {
        Path targetPath = validateAndResolvePath(path);

        if (Files.exists(targetPath)) {
            throw new FileOperationException("Directory already exists: " + path);
        }

        try {
            Files.createDirectories(targetPath);
            log.info("Directory created successfully: {}", targetPath);
            return convertToFileInfo(targetPath);
        } catch (IOException e) {
            throw new FileOperationException("Failed to create directory: " + path, e);
        }
    }

    /**
     * Deletes a file or directory.
     */
    public void deleteFile(String path) {
        Path targetPath = validateAndResolvePath(path);

        if (!Files.exists(targetPath)) {
            throw new FileOperationException("File or directory does not exist: " + path);
        }

        try {
            if (Files.isDirectory(targetPath)) {
                FileUtils.deleteDirectory(targetPath.toFile());
            } else {
                Files.delete(targetPath);
            }
            log.info("Deleted successfully: {}", targetPath);
        } catch (IOException e) {
            throw new FileOperationException("Failed to delete: " + path, e);
        }
    }

    /**
     * Renames or moves a file or directory.
     */
    public FileInfoDto renameFile(String sourcePath, String targetPath) {
        Path source = validateAndResolvePath(sourcePath);
        Path target = validateAndResolvePath(targetPath);

        if (!Files.exists(source)) {
            throw new FileOperationException("Source does not exist: " + sourcePath);
        }

        if (Files.exists(target)) {
            throw new FileOperationException("Target already exists: " + targetPath);
        }

        try {
            Files.move(source, target, StandardCopyOption.ATOMIC_MOVE);
            log.info("Renamed/moved from {} to {}", source, target);
            return convertToFileInfo(target);
        } catch (IOException e) {
            throw new FileOperationException("Failed to rename/move file", e);
        }
    }

    /**
     * Converts a Path to a FileInfoDto.
     */
    private FileInfoDto convertToFileInfo(Path path) {
        try {
            File file = path.toFile();
            String relativePath = homeDirectory.relativize(path).toString();

            return FileInfoDto.builder()
                    .name(path.getFileName().toString())
                    .path(relativePath.isEmpty() ? "/" : "/" + relativePath.replace("\\", "/"))
                    .type(Files.isDirectory(path) ? "directory" : "file")
                    .size(Files.isDirectory(path) ? 0 : Files.size(path))
                    .lastModified(file.lastModified())
                    .readable(file.canRead())
                    .writable(file.canWrite())
                    .executable(file.canExecute())
                    .build();
        } catch (IOException e) {
            throw new FileOperationException("Failed to get file info", e);
        }
    }
}
