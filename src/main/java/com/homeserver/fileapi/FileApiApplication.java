package com.homeserver.fileapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for the Home Directory File REST API.
 * This application provides REST endpoints for managing files and directories
 * in the user's home directory on a Linux server.
 */
@SpringBootApplication
public class FileApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(FileApiApplication.class, args);
    }
}
