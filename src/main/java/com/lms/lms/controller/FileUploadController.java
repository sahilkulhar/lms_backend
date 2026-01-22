package com.lms.lms.controller;

import com.lms.lms.dto.FileUploadResponse;
import com.lms.lms.entity.FileUpload;
import com.lms.lms.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileUploadController {

    private final FileUploadService fileUploadService;

    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam Long userId,
            @RequestParam FileUpload.FileCategory category,
            @RequestParam(required = false) Long relatedEntityId) {

        try {
            FileUploadResponse response = fileUploadService.uploadFile(file, userId, category, relatedEntityId);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (SecurityException e) {
            log.warn("Security violation during file upload: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Security violation: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        } catch (IllegalArgumentException e) {
            log.warn("Invalid file upload request: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (IOException e) {
            log.error("Failed to upload file: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to upload file: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<FileUploadResponse> getFileById(@PathVariable Long id) {
        return ResponseEntity.ok(fileUploadService.getFileById(id));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<FileUploadResponse>> getUserFiles(@PathVariable Long userId) {
        return ResponseEntity.ok(fileUploadService.getUserFiles(userId));
    }

    @GetMapping("/entity")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<FileUploadResponse>> getFilesByEntity(
            @RequestParam FileUpload.FileCategory category,
            @RequestParam Long relatedEntityId) {
        return ResponseEntity.ok(fileUploadService.getFilesByEntity(category, relatedEntityId));
    }

    @GetMapping("/{id}/download")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> downloadFile(@PathVariable Long id) {
        try {
            FileUploadResponse fileInfo = fileUploadService.getFileById(id);
            byte[] data = fileUploadService.downloadFile(id);

            ByteArrayResource resource = new ByteArrayResource(data);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(fileInfo.getFileType()))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + fileInfo.getFileName() + "\"")
                    .contentLength(data.length)
                    .body(resource);
        } catch (SecurityException e) {
            log.warn("Security violation during file download: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Access denied");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        } catch (IOException e) {
            log.error("Failed to download file: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to download file");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<?> deleteFile(@PathVariable Long id) {
        try {
            fileUploadService.deleteFile(id);
            return ResponseEntity.noContent().build();
        } catch (IOException e) {
            log.error("Failed to delete file: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to delete file");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}