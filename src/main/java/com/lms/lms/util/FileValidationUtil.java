package com.lms.lms.util;

import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

public class FileValidationUtil {

    // Allowed file extensions
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            // Documents
            ".pdf", ".doc", ".docx", ".txt", ".rtf",
            // Images
            ".jpg", ".jpeg", ".png", ".gif", ".svg",
            // Spreadsheets
            ".xls", ".xlsx", ".csv",
            // Presentations
            ".ppt", ".pptx",
            // Archives
            ".zip", ".rar",
            // Code
            ".java", ".py", ".js", ".html", ".css", ".json", ".xml"
    );

    // Allowed MIME types
    private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList(
            // Documents
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "text/plain",
            "application/rtf",
            // Images
            "image/jpeg",
            "image/png",
            "image/gif",
            "image/svg+xml",
            // Spreadsheets
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "text/csv",
            // Presentations
            "application/vnd.ms-powerpoint",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation",
            // Archives
            "application/zip",
            "application/x-rar-compressed",
            // Code
            "text/html",
            "text/css",
            "application/javascript",
            "application/json",
            "application/xml",
            "text/xml"
    );

    // Dangerous extensions that should never be allowed
    private static final List<String> DANGEROUS_EXTENSIONS = Arrays.asList(
            ".exe", ".bat", ".cmd", ".sh", ".ps1", ".vbs", ".jar", ".com", ".msi",
            ".app", ".deb", ".rpm", ".dmg", ".pkg", ".apk", ".dll", ".so", ".dylib"
    );

    // Maximum file sizes per category (in bytes)
    private static final long MAX_DOCUMENT_SIZE = 10 * 1024 * 1024; // 10 MB
    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024; // 5 MB
    private static final long MAX_ARCHIVE_SIZE = 50 * 1024 * 1024; // 50 MB

    /**
     * Validate file for security
     */
    public static void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid filename");
        }

        // Check for path traversal attempts
        if (originalFilename.contains("..") || originalFilename.contains("/") || originalFilename.contains("\\")) {
            throw new SecurityException("Invalid filename - path traversal attempt detected");
        }

        // Check file extension
        String extension = getFileExtension(originalFilename).toLowerCase();

        // Block dangerous extensions
        if (DANGEROUS_EXTENSIONS.contains(extension)) {
            throw new SecurityException("File type not allowed: " + extension);
        }

        // Check if extension is allowed
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new SecurityException("File extension not allowed: " + extension);
        }

        // Check MIME type
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType)) {
            throw new SecurityException("File MIME type not allowed: " + contentType);
        }

        // Check file size based on type
        validateFileSize(file, extension);

        // Validate filename length
        if (originalFilename.length() > 255) {
            throw new IllegalArgumentException("Filename too long (max 255 characters)");
        }
    }

    /**
     * Validate file size based on type
     */
    private static void validateFileSize(MultipartFile file, String extension) {
        long fileSize = file.getSize();

        if (isImageFile(extension)) {
            if (fileSize > MAX_IMAGE_SIZE) {
                throw new IllegalArgumentException("Image file too large (max 5 MB)");
            }
        } else if (isArchiveFile(extension)) {
            if (fileSize > MAX_ARCHIVE_SIZE) {
                throw new IllegalArgumentException("Archive file too large (max 50 MB)");
            }
        } else {
            if (fileSize > MAX_DOCUMENT_SIZE) {
                throw new IllegalArgumentException("Document file too large (max 10 MB)");
            }
        }
    }

    /**
     * Get file extension from filename
     */
    public static String getFileExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex);
    }

    /**
     * Sanitize filename - remove special characters
     */
    public static String sanitizeFilename(String filename) {
        if (filename == null) {
            return "";
        }
        // Remove any characters that aren't alphanumeric, dash, underscore, or dot
        return filename.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    /**
     * Check if file is an image
     */
    private static boolean isImageFile(String extension) {
        return Arrays.asList(".jpg", ".jpeg", ".png", ".gif", ".svg").contains(extension);
    }

    /**
     * Check if file is an archive
     */
    private static boolean isArchiveFile(String extension) {
        return Arrays.asList(".zip", ".rar").contains(extension);
    }
}