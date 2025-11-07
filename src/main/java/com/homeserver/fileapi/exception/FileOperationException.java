package com.homeserver.fileapi.exception;

/**
 * Exception thrown when file operations fail.
 */
public class FileOperationException extends RuntimeException {
    public FileOperationException(String message) {
        super(message);
    }

    public FileOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
