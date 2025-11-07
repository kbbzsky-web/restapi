package com.homeserver.fileapi.controller;

import com.homeserver.fileapi.dto.ApiResponse;
import com.homeserver.fileapi.dto.FileInfoDto;
import com.homeserver.fileapi.dto.FileUploadResponse;
import com.homeserver.fileapi.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * REST Controller for file operations in the home directory.
 */
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Tag(name = "File Management", description = "APIs for managing files and directories")
public class FileController {

    private final FileService fileService;

    @GetMapping("/list")
    @Operation(summary = "List files and directories", description = "Lists all files and directories in the specified path")
    public ResponseEntity<ApiResponse<List<FileInfoDto>>> listFiles(
            @Parameter(description = "Relative path within home directory", example = "Documents")
            @RequestParam(defaultValue = "") String path) {
        List<FileInfoDto> files = fileService.listFiles(path);
        return ResponseEntity.ok(ApiResponse.success(files));
    }

    @GetMapping("/info")
    @Operation(summary = "Get file information", description = "Gets detailed information about a file or directory")
    public ResponseEntity<ApiResponse<FileInfoDto>> getFileInfo(
            @Parameter(description = "Relative path within home directory", example = "Documents/file.txt")
            @RequestParam String path) {
        FileInfoDto fileInfo = fileService.getFileInfo(path);
        return ResponseEntity.ok(ApiResponse.success(fileInfo));
    }

    @GetMapping("/download")
    @Operation(summary = "Download file", description = "Downloads a file from the home directory")
    public ResponseEntity<Resource> downloadFile(
            @Parameter(description = "Relative path within home directory", example = "Documents/file.txt")
            @RequestParam String path) {
        Resource resource = fileService.readFile(path);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @GetMapping("/read")
    @Operation(summary = "Read file content", description = "Reads and returns the content of a text file")
    public ResponseEntity<ApiResponse<String>> readFileContent(
            @Parameter(description = "Relative path within home directory", example = "Documents/file.txt")
            @RequestParam String path) {
        String content = fileService.readFileAsText(path);
        return ResponseEntity.ok(ApiResponse.success(content));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload file", description = "Uploads a file to the specified path in the home directory")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadFile(
            @Parameter(description = "Relative path within home directory", example = "Documents")
            @RequestParam String path,
            @Parameter(description = "File to upload")
            @RequestParam("file") MultipartFile file) {
        FileInfoDto fileInfo = fileService.uploadFile(path, file);

        FileUploadResponse response = FileUploadResponse.builder()
                .filename(fileInfo.getName())
                .path(fileInfo.getPath())
                .size(fileInfo.getSize())
                .message("File uploaded successfully")
                .build();

        return ResponseEntity.ok(ApiResponse.success("File uploaded successfully", response));
    }

    @PostMapping("/create")
    @Operation(summary = "Create file", description = "Creates a new file with optional content")
    public ResponseEntity<ApiResponse<FileInfoDto>> createFile(
            @Parameter(description = "Relative path within home directory", example = "Documents/newfile.txt")
            @RequestParam String path,
            @Parameter(description = "Initial content for the file")
            @RequestParam(required = false) String content) {
        FileInfoDto fileInfo = fileService.createFile(path, content);
        return ResponseEntity.ok(ApiResponse.success("File created successfully", fileInfo));
    }

    @PostMapping("/mkdir")
    @Operation(summary = "Create directory", description = "Creates a new directory")
    public ResponseEntity<ApiResponse<FileInfoDto>> createDirectory(
            @Parameter(description = "Relative path within home directory", example = "Documents/newfolder")
            @RequestParam String path) {
        FileInfoDto dirInfo = fileService.createDirectory(path);
        return ResponseEntity.ok(ApiResponse.success("Directory created successfully", dirInfo));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "Delete file or directory", description = "Deletes a file or directory (including all contents)")
    public ResponseEntity<ApiResponse<Void>> deleteFile(
            @Parameter(description = "Relative path within home directory", example = "Documents/file.txt")
            @RequestParam String path) {
        fileService.deleteFile(path);
        return ResponseEntity.ok(ApiResponse.success("Deleted successfully", null));
    }

    @PutMapping("/rename")
    @Operation(summary = "Rename or move file", description = "Renames or moves a file or directory")
    public ResponseEntity<ApiResponse<FileInfoDto>> renameFile(
            @Parameter(description = "Source path", example = "Documents/oldname.txt")
            @RequestParam String source,
            @Parameter(description = "Target path", example = "Documents/newname.txt")
            @RequestParam String target) {
        FileInfoDto fileInfo = fileService.renameFile(source, target);
        return ResponseEntity.ok(ApiResponse.success("Renamed/moved successfully", fileInfo));
    }

    @GetMapping("/")
    @Operation(summary = "API Status", description = "Check if the API is running")
    public ResponseEntity<ApiResponse<String>> status() {
        return ResponseEntity.ok(ApiResponse.success("File API is running", "OK"));
    }
}
