package com.example.rag.controller;

import com.example.rag.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
@Slf4j
public class FileController {
    private final FileService fileService;

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Map<String, String>> upload(@RequestPart("file") MultipartFile file) {
        log.info("=== File Upload Request Received ===");
        log.info("File name: {}", file.getOriginalFilename());
        log.info("Content type: {}", file.getContentType());
        log.info("File size: {} bytes", file.getSize());

        try {
            String result = fileService.processFile(file);
            return ResponseEntity.ok(Collections.singletonMap("message", result));
        } catch (Exception e) {
            log.error("Error processing file: {}", e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("error", "Error processing file: " + e.getMessage()));
        }
    }

    @PostMapping("/upload-cloudinary")
    public ResponseEntity<String> uploadCloudinary(@RequestParam("file") MultipartFile file) {
        try {
            String url = fileService.uploadFile(file);
            return ResponseEntity.ok("Uploaded: " + url);
        } catch (IOException e) {
            return ResponseEntity.badRequest().body("Upload failed");
        }
    }

    @GetMapping("/test")
    public String test() {
        return "API is working!";
    }
}