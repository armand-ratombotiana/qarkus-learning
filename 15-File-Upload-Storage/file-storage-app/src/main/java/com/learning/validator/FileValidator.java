package com.learning.validator;

import jakarta.enterprise.context.ApplicationScoped;
import org.apache.tika.Tika;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Service for validating uploaded files.
 */
@ApplicationScoped
public class FileValidator {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileValidator.class);

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB
    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024; // 5 MB

    private static final Set<String> ALLOWED_IMAGE_TYPES = new HashSet<>(Arrays.asList(
            "image/jpeg",
            "image/png",
            "image/gif",
            "image/webp",
            "image/svg+xml"
    ));

    private static final Set<String> ALLOWED_DOCUMENT_TYPES = new HashSet<>(Arrays.asList(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "text/plain",
            "text/csv"
    ));

    private static final Set<String> DANGEROUS_EXTENSIONS = new HashSet<>(Arrays.asList(
            "exe", "bat", "cmd", "sh", "ps1", "vbs", "jar", "dll", "so"
    ));

    private final Tika tika = new Tika();

    /**
     * Validates file size.
     *
     * @param size file size in bytes
     * @return validation result
     */
    public ValidationResult validateSize(long size) {
        if (size <= 0) {
            return ValidationResult.error("File is empty");
        }

        if (size > MAX_FILE_SIZE) {
            return ValidationResult.error("File size exceeds maximum allowed size of " +
                    (MAX_FILE_SIZE / 1024 / 1024) + " MB");
        }

        return ValidationResult.success();
    }

    /**
     * Validates image file size.
     *
     * @param size file size in bytes
     * @return validation result
     */
    public ValidationResult validateImageSize(long size) {
        if (size <= 0) {
            return ValidationResult.error("Image is empty");
        }

        if (size > MAX_IMAGE_SIZE) {
            return ValidationResult.error("Image size exceeds maximum allowed size of " +
                    (MAX_IMAGE_SIZE / 1024 / 1024) + " MB");
        }

        return ValidationResult.success();
    }

    /**
     * Detects and validates file content type.
     *
     * @param inputStream file input stream
     * @param filename    original filename
     * @return validation result with detected MIME type
     */
    public ValidationResult validateContentType(InputStream inputStream, String filename) {
        try {
            String detectedType = tika.detect(inputStream, filename);

            LOGGER.debug("Detected content type: {} for file: {}", detectedType, filename);

            // Check if it's an allowed type
            if (!ALLOWED_IMAGE_TYPES.contains(detectedType) &&
                !ALLOWED_DOCUMENT_TYPES.contains(detectedType)) {
                return ValidationResult.error("File type not allowed: " + detectedType);
            }

            return ValidationResult.success(detectedType);

        } catch (IOException e) {
            LOGGER.error("Error detecting content type", e);
            return ValidationResult.error("Unable to detect file type");
        }
    }

    /**
     * Validates filename.
     *
     * @param filename filename to validate
     * @return validation result
     */
    public ValidationResult validateFilename(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            return ValidationResult.error("Filename is required");
        }

        // Check for path traversal
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            return ValidationResult.error("Invalid filename: contains path characters");
        }

        // Check for dangerous extensions
        String extension = getFileExtension(filename);
        if (DANGEROUS_EXTENSIONS.contains(extension.toLowerCase())) {
            return ValidationResult.error("File extension not allowed: " + extension);
        }

        // Check filename length
        if (filename.length() > 255) {
            return ValidationResult.error("Filename too long (max 255 characters)");
        }

        return ValidationResult.success();
    }

    /**
     * Performs complete file validation.
     *
     * @param inputStream file input stream
     * @param filename    original filename
     * @param size        file size
     * @return validation result
     */
    public ValidationResult validateFile(InputStream inputStream, String filename, long size) {
        // Validate filename
        ValidationResult filenameResult = validateFilename(filename);
        if (!filenameResult.isValid()) {
            return filenameResult;
        }

        // Validate size
        ValidationResult sizeResult = validateSize(size);
        if (!sizeResult.isValid()) {
            return sizeResult;
        }

        // Validate content type
        return validateContentType(inputStream, filename);
    }

    /**
     * Checks if file is an image.
     *
     * @param contentType MIME type
     * @return true if image
     */
    public boolean isImage(String contentType) {
        return ALLOWED_IMAGE_TYPES.contains(contentType);
    }

    /**
     * Gets file extension.
     *
     * @param filename filename
     * @return extension (without dot)
     */
    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot == -1) {
            return "";
        }
        return filename.substring(lastDot + 1);
    }

    /**
     * Validation result class.
     */
    public static class ValidationResult {
        private final boolean valid;
        private final String message;
        private final String detectedMimeType;

        private ValidationResult(boolean valid, String message, String detectedMimeType) {
            this.valid = valid;
            this.message = message;
            this.detectedMimeType = detectedMimeType;
        }

        public static ValidationResult success() {
            return new ValidationResult(true, "Valid", null);
        }

        public static ValidationResult success(String detectedMimeType) {
            return new ValidationResult(true, "Valid", detectedMimeType);
        }

        public static ValidationResult error(String message) {
            return new ValidationResult(false, message, null);
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }

        public String getDetectedMimeType() {
            return detectedMimeType;
        }
    }
}
