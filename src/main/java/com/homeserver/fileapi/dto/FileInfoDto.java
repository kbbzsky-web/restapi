package com.homeserver.fileapi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for file and directory information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileInfoDto {
    private String name;
    private String path;
    private String type; // "file" or "directory"
    private long size;
    private long lastModified;
    private boolean readable;
    private boolean writable;
    private boolean executable;
}
