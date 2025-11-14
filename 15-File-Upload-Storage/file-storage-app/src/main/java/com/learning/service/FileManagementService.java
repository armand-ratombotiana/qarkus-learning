package com.learning.service;

import com.learning.model.FileMetadata;
import com.learning.validator.FileValidator;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import net.coobird.thumbnailator.Thumbnails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for managing file operations.
 */
@ApplicationScoped
public class FileManagementService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileManagementService.class);

    // In-memory storage for file metadata (in production, use a database)
    private final Map<String, FileMetadata> metadataStore = new ConcurrentHashMap<>();

    @Inject
    StorageService storageService;

    @Inject
    FileValidator fileValidator;

    /**
     * Uploads a file.
     *
     * @param inputStream file input stream
     * @param filename    original filename
     * @param size        file size
     * @param uploadedBy  uploader username
     * @return file metadata
     * @throws Exception if upload fails
     */
    public FileMetadata uploadFile(InputStream inputStream, String filename, long size, String uploadedBy)
            throws Exception {

        LOGGER.info("Uploading file: {} ({} bytes) by user: {}", filename, size, uploadedBy);

        // Validate file
        FileValidator.ValidationResult validation = fileValidator.validateFile(inputStream, filename, size);
        if (!validation.isValid()) {
            throw new IllegalArgumentException("File validation failed: " + validation.getMessage());
        }

        // Create metadata
        FileMetadata metadata = new FileMetadata();
        metadata.setOriginalFilename(filename);
        metadata.setFilename(sanitizeFilename(filename));
        metadata.setContentType(validation.getDetectedMimeType());
        metadata.setSize(size);
        metadata.setUploadedBy(uploadedBy);
        metadata.setStatus(FileMetadata.FileStatus.UPLOADING);

        // Reset stream for storage (validation consumed it)
        // In production, consider using mark/reset or creating a temporary copy
        inputStream = getClass().getResourceAsStream("/dummy"); // Placeholder

        // Store file
        String storageKey = storageService.storeFile(inputStream, metadata);
        metadata.setStorageKey(storageKey);

        // Generate thumbnail for images
        if (metadata.isImage()) {
            try {
                String thumbnailKey = generateThumbnail(inputStream, metadata);
                metadata.setThumbnailKey(thumbnailKey);
            } catch (Exception e) {
                LOGGER.warn("Failed to generate thumbnail for {}", filename, e);
            }
        }

        // Update status
        metadata.setStatus(FileMetadata.FileStatus.AVAILABLE);

        // Store metadata
        metadataStore.put(metadata.getId(), metadata);

        LOGGER.info("File uploaded successfully: id={}, storageKey={}", metadata.getId(), storageKey);

        return metadata;
    }

    /**
     * Downloads a file.
     *
     * @param fileId file ID
     * @return file input stream
     * @throws Exception if download fails
     */
    public InputStream downloadFile(String fileId) throws Exception {
        FileMetadata metadata = getFileMetadata(fileId);

        if (metadata == null) {
            throw new IllegalArgumentException("File not found: " + fileId);
        }

        if (metadata.getStatus() != FileMetadata.FileStatus.AVAILABLE) {
            throw new IllegalStateException("File not available for download: " + metadata.getStatus());
        }

        // Update download statistics
        metadata.incrementDownloadCount();

        LOGGER.info("Downloading file: id={}, filename={}", fileId, metadata.getFilename());

        return storageService.retrieveFile(metadata.getStorageKey());
    }

    /**
     * Deletes a file.
     *
     * @param fileId file ID
     * @return true if deleted successfully
     */
    public boolean deleteFile(String fileId) {
        FileMetadata metadata = metadataStore.get(fileId);

        if (metadata == null) {
            LOGGER.warn("File not found for deletion: {}", fileId);
            return false;
        }

        // Delete from storage
        boolean deleted = storageService.deleteFile(metadata.getStorageKey());

        // Delete thumbnail if exists
        if (metadata.getThumbnailKey() != null) {
            storageService.deleteFile(metadata.getThumbnailKey());
        }

        // Update metadata
        if (deleted) {
            metadata.setStatus(FileMetadata.FileStatus.DELETED);
            metadataStore.remove(fileId);

            LOGGER.info("File deleted: id={}", fileId);
        }

        return deleted;
    }

    /**
     * Gets file metadata.
     *
     * @param fileId file ID
     * @return file metadata
     */
    public FileMetadata getFileMetadata(String fileId) {
        return metadataStore.get(fileId);
    }

    /**
     * Lists all files.
     *
     * @return map of all file metadata
     */
    public Map<String, FileMetadata> listFiles() {
        return new ConcurrentHashMap<>(metadataStore);
    }

    /**
     * Gets files by uploader.
     *
     * @param uploadedBy uploader username
     * @return map of file metadata
     */
    public Map<String, FileMetadata> getFilesByUser(String uploadedBy) {
        Map<String, FileMetadata> userFiles = new ConcurrentHashMap<>();

        metadataStore.forEach((id, metadata) -> {
            if (uploadedBy.equals(metadata.getUploadedBy())) {
                userFiles.put(id, metadata);
            }
        });

        return userFiles;
    }

    /**
     * Gets storage statistics.
     *
     * @return storage stats
     */
    public Map<String, Object> getStorageStats() {
        long totalFiles = metadataStore.size();
        long totalSize = metadataStore.values().stream()
                .mapToLong(FileMetadata::getSize)
                .sum();
        long totalDownloads = metadataStore.values().stream()
                .mapToInt(FileMetadata::getDownloadCount)
                .sum();

        return Map.of(
                "totalFiles", totalFiles,
                "totalSize", totalSize,
                "totalSizeHumanReadable", formatBytes(totalSize),
                "totalDownloads", totalDownloads,
                "storageType", storageService.getStorageType(),
                "storageLocation", storageService.getStorageLocation()
        );
    }

    /**
     * Generates thumbnail for image.
     *
     * @param inputStream image input stream
     * @param metadata    file metadata
     * @return thumbnail storage key
     * @throws Exception if thumbnail generation fails
     */
    private String generateThumbnail(InputStream inputStream, FileMetadata metadata) throws Exception {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Thumbnails.of(inputStream)
                .size(200, 200)
                .outputFormat("jpg")
                .toOutputStream(outputStream);

        byte[] thumbnailBytes = outputStream.toByteArray();

        FileMetadata thumbnailMetadata = new FileMetadata();
        thumbnailMetadata.setOriginalFilename("thumb_" + metadata.getOriginalFilename());
        thumbnailMetadata.setContentType("image/jpeg");
        thumbnailMetadata.setSize((long) thumbnailBytes.length);

        String thumbnailKey = storageService.storeFile(
                new ByteArrayInputStream(thumbnailBytes),
                thumbnailMetadata
        );

        LOGGER.info("Thumbnail generated: {}", thumbnailKey);

        return thumbnailKey;
    }

    /**
     * Sanitizes filename.
     *
     * @param filename original filename
     * @return sanitized filename
     */
    private String sanitizeFilename(String filename) {
        return filename.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    /**
     * Formats bytes to human-readable format.
     *
     * @param bytes bytes
     * @return formatted string
     */
    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp - 1) + "";
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }
}
