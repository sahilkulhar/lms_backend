package com.lms.lms.service;

import com.lms.lms.dto.FileUploadResponse;
import com.lms.lms.entity.FileUpload;
import com.lms.lms.entity.User;
import com.lms.lms.exception.ResourceNotFoundException;
import com.lms.lms.repository.FileUploadRepository;
import com.lms.lms.repository.UserRepository;
import com.lms.lms.util.FileValidationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileUploadService {

    private final FileUploadRepository fileUploadRepository;
    private final UserRepository userRepository;

    @Value("${file.upload.dir:uploads}")
    private String uploadDir;

    @Transactional
    public FileUploadResponse uploadFile(
            MultipartFile file,
            Long userId,
            FileUpload.FileCategory category,
            Long relatedEntityId) throws IOException {

        // Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // SECURITY: Validate file
        try {
            FileValidationUtil.validateFile(file);
        } catch (SecurityException | IllegalArgumentException e) {
            log.error("File validation failed for user {}: {}", userId, e.getMessage());
            throw new RuntimeException("File validation failed: " + e.getMessage());
        }

        // Create upload directory if not exists
        Path uploadPath = createUploadDirectory();

        // Generate secure filename
        String originalFilename = file.getOriginalFilename();
        String sanitizedFilename = FileValidationUtil.sanitizeFilename(originalFilename);
        String fileExtension = FileValidationUtil.getFileExtension(sanitizedFilename);
        String uniqueFilename = generateUniqueFilename() + fileExtension;

        // Save file to disk
        Path filePath = uploadPath.resolve(uniqueFilename);

        // SECURITY: Prevent path traversal
        if (!filePath.normalize().startsWith(uploadPath.normalize())) {
            throw new SecurityException("Path traversal attempt detected");
        }

        try {
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            log.info("File uploaded successfully: {} by user {}", uniqueFilename, userId);
        } catch (IOException e) {
            log.error("Failed to save file: {}", e.getMessage());
            throw new IOException("Failed to save file: " + e.getMessage());
        }

        // Calculate file hash for integrity
        String fileHash = calculateFileHash(file);

        // Save metadata to database
        FileUpload fileUpload = FileUpload.builder()
                .fileName(sanitizedFilename)
                .fileType(file.getContentType())
                .fileSize(file.getSize())
                .filePath(filePath.toString())
                .uploadedBy(user)
                .category(category)
                .relatedEntityId(relatedEntityId)
                .build();

        FileUpload savedFile = fileUploadRepository.save(fileUpload);

        return mapToResponse(savedFile);
    }

    public FileUploadResponse getFileById(Long id) {
        FileUpload file = fileUploadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));
        return mapToResponse(file);
    }

    public List<FileUploadResponse> getUserFiles(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return fileUploadRepository.findByUploadedBy(user).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<FileUploadResponse> getFilesByEntity(FileUpload.FileCategory category, Long relatedEntityId) {
        return fileUploadRepository.findByCategoryAndRelatedEntityId(category, relatedEntityId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public byte[] downloadFile(Long id) throws IOException {
        FileUpload file = fileUploadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        Path filePath = Paths.get(file.getFilePath());

        // SECURITY: Verify file is within upload directory
        Path uploadPath = Paths.get(uploadDir).normalize();
        if (!filePath.normalize().startsWith(uploadPath)) {
            throw new SecurityException("Access denied - file outside upload directory");
        }

        // SECURITY: Check file exists
        if (!Files.exists(filePath)) {
            throw new ResourceNotFoundException("File not found on disk");
        }

        log.info("File downloaded: {}", file.getFileName());
        return Files.readAllBytes(filePath);
    }

    @Transactional
    public void deleteFile(Long id) throws IOException {
        FileUpload file = fileUploadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        // Delete from disk
        Path filePath = Paths.get(file.getFilePath());

        // SECURITY: Verify file is within upload directory
        Path uploadPath = Paths.get(uploadDir).normalize();
        if (!filePath.normalize().startsWith(uploadPath)) {
            throw new SecurityException("Access denied - file outside upload directory");
        }

        Files.deleteIfExists(filePath);

        // Delete from database
        fileUploadRepository.delete(file);

        log.info("File deleted: {} by system", file.getFileName());
    }

    /**
     * Create upload directory if it doesn't exist
     */
    private Path createUploadDirectory() throws IOException {
        Path uploadPath = Paths.get(uploadDir).normalize().toAbsolutePath();

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
            log.info("Upload directory created: {}", uploadPath);
        }

        return uploadPath;
    }

    /**
     * Generate unique filename using UUID
     */
    private String generateUniqueFilename() {
        return UUID.randomUUID().toString();
    }

    /**
     * Calculate SHA-256 hash of file for integrity verification
     */
    private String calculateFileHash(MultipartFile file) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(file.getBytes());

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException | IOException e) {
            log.error("Failed to calculate file hash: {}", e.getMessage());
            return null;
        }
    }

    private FileUploadResponse mapToResponse(FileUpload file) {
        return FileUploadResponse.builder()
                .id(file.getId())
                .fileName(file.getFileName())
                .fileType(file.getFileType())
                .fileSize(file.getFileSize())
                .downloadUrl("/api/files/" + file.getId() + "/download")
                .uploadedAt(file.getUploadedAt())
                .build();
    }
}