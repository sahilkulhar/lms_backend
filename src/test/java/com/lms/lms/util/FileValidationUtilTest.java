package com.lms.lms.util;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.*;

class FileValidationUtilTest {

    @Test
    void shouldValidatePdfFile() {
        MultipartFile file = new MockMultipartFile(
                "file",
                "document.pdf",
                "application/pdf",
                "test content".getBytes()
        );

        assertDoesNotThrow(() -> FileValidationUtil.validateFile(file));
    }

    @Test
    void shouldRejectExecutableFile() {
        MultipartFile file = new MockMultipartFile(
                "file",
                "malware.exe",
                "application/octet-stream",
                "malicious content".getBytes()
        );

        SecurityException exception = assertThrows(
                SecurityException.class,
                () -> FileValidationUtil.validateFile(file)
        );

        assertTrue(exception.getMessage().contains("not allowed"));
    }

    @Test
    void shouldRejectPathTraversal() {
        MultipartFile file = new MockMultipartFile(
                "file",
                "../../../etc/passwd",
                "text/plain",
                "content".getBytes()
        );

        SecurityException exception = assertThrows(
                SecurityException.class,
                () -> FileValidationUtil.validateFile(file)
        );

        assertTrue(exception.getMessage().contains("path traversal"));
    }

    @Test
    void shouldGetFileExtension() {
        String extension = FileValidationUtil.getFileExtension("document.pdf");
        assertEquals(".pdf", extension);
    }

    @Test
    void shouldSanitizeFilename() {
        String sanitized = FileValidationUtil.sanitizeFilename("test file @#$.pdf");
        assertEquals("test_file____.pdf", sanitized);
    }
}