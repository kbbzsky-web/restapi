package com.homeserver.fileapi.exception;

/**
 * Exception thrown when a security violation is detected (e.g., path traversal attempt).
 */
public class SecurityViolationException extends RuntimeException {
    public SecurityViolationException(String message) {
        super(message);
    }
}
