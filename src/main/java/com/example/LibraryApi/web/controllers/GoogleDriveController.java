package com.example.LibraryApi.web.controllers;

import com.example.LibraryApi.service.GoogleDriveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/drive")
public class GoogleDriveController {

    @Autowired
    private GoogleDriveService googleDriveService;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folder", defaultValue = "uploads") String folderName) {
        try {
            String fileUrl = googleDriveService.uploadFile(file, folderName);
            return ResponseEntity.ok(fileUrl);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error uploading file: " + e.getMessage());
        }
    }

    @GetMapping("/test")
    public ResponseEntity<String> testConnection() {
        boolean isConnected = googleDriveService.testConnection();
        if (isConnected) {
            return ResponseEntity.ok("Google Drive connection successful");
        } else {
            return ResponseEntity.internalServerError()
                    .body("Google Drive connection failed");
        }
    }
}
