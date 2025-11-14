package com.learning.service;

import com.learning.model.FileMetadata;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing file storage (local and S3).
 */
@ApplicationScoped
public class StorageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(StorageService.class);

    @ConfigProperty(name = "storage.type", defaultValue = "local")
    String storageType;

    @ConfigProperty(name = "storage.local.path", defaultValue = "storage/uploads")
    String localStoragePath;

    @ConfigProperty(name = "storage.s3.bucket", defaultValue = "quarkus-files")
    String s3Bucket;

    @ConfigProperty(name = "storage.s3.enabled", defaultValue = "false")
    boolean s3Enabled;

    Optional<S3Client> s3Client;

    /**
     * Stores a file.
     *
     * @param inputStream file input stream
     * @param metadata    file metadata
     * @return storage key
     * @throws IOException if storage fails
     */
    public String storeFile(InputStream inputStream, FileMetadata metadata) throws IOException {
        String storageKey = generateStorageKey(metadata.getOriginalFilename());

        if (s3Enabled && s3Client.isPresent()) {
            return storeToS3(inputStream, storageKey, metadata);
        } else {
            return storeLocally(inputStream, storageKey);
        }
    }

    /**
     * Stores file locally.
     *
     * @param inputStream file input stream
     * @param storageKey  storage key
     * @return storage key
     * @throws IOException if storage fails
     */
    private String storeLocally(InputStream inputStream, String storageKey) throws IOException {
        Path storagePath = Paths.get(localStoragePath);

        // Create directory if it doesn't exist
        if (!Files.exists(storagePath)) {
            Files.createDirectories(storagePath);
        }

        Path filePath = storagePath.resolve(storageKey);

        Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);

        LOGGER.info("File stored locally: {}", filePath);

        return storageKey;
    }

    /**
     * Stores file to S3.
     *
     * @param inputStream file input stream
     * @param storageKey  storage key
     * @param metadata    file metadata
     * @return storage key
     */
    private String storeToS3(InputStream inputStream, String storageKey, FileMetadata metadata) {
        try {
            PutObjectRequest putRequest = PutObjectRequest.builder()
                    .bucket(s3Bucket)
                    .key(storageKey)
                    .contentType(metadata.getContentType())
                    .metadata(java.util.Map.of(
                            "original-filename", metadata.getOriginalFilename(),
                            "uploaded-by", metadata.getUploadedBy() != null ? metadata.getUploadedBy() : "anonymous"
                    ))
                    .build();

            s3Client.get().putObject(putRequest, RequestBody.fromInputStream(inputStream, metadata.getSize()));

            LOGGER.info("File stored to S3: bucket={}, key={}", s3Bucket, storageKey);

            return storageKey;

        } catch (Exception e) {
            LOGGER.error("Failed to store file to S3", e);
            throw new RuntimeException("Failed to store file to S3", e);
        }
    }

    /**
     * Retrieves a file.
     *
     * @param storageKey storage key
     * @return file as InputStream
     * @throws IOException if retrieval fails
     */
    public InputStream retrieveFile(String storageKey) throws IOException {
        if (s3Enabled && s3Client.isPresent()) {
            return retrieveFromS3(storageKey);
        } else {
            return retrieveLocally(storageKey);
        }
    }

    /**
     * Retrieves file locally.
     *
     * @param storageKey storage key
     * @return file as InputStream
     * @throws IOException if retrieval fails
     */
    private InputStream retrieveLocally(String storageKey) throws IOException {
        Path filePath = Paths.get(localStoragePath, storageKey);

        if (!Files.exists(filePath)) {
            throw new IOException("File not found: " + storageKey);
        }

        return Files.newInputStream(filePath);
    }

    /**
     * Retrieves file from S3.
     *
     * @param storageKey storage key
     * @return file as InputStream
     */
    private InputStream retrieveFromS3(String storageKey) {
        try {
            GetObjectRequest getRequest = GetObjectRequest.builder()
                    .bucket(s3Bucket)
                    .key(storageKey)
                    .build();

            return s3Client.get().getObject(getRequest);

        } catch (Exception e) {
            LOGGER.error("Failed to retrieve file from S3", e);
            throw new RuntimeException("Failed to retrieve file from S3", e);
        }
    }

    /**
     * Deletes a file.
     *
     * @param storageKey storage key
     * @return true if deleted successfully
     */
    public boolean deleteFile(String storageKey) {
        try {
            if (s3Enabled && s3Client.isPresent()) {
                return deleteFromS3(storageKey);
            } else {
                return deleteLocally(storageKey);
            }
        } catch (Exception e) {
            LOGGER.error("Failed to delete file: {}", storageKey, e);
            return false;
        }
    }

    /**
     * Deletes file locally.
     *
     * @param storageKey storage key
     * @return true if deleted successfully
     */
    private boolean deleteLocally(String storageKey) {
        try {
            Path filePath = Paths.get(localStoragePath, storageKey);
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            LOGGER.error("Failed to delete local file: {}", storageKey, e);
            return false;
        }
    }

    /**
     * Deletes file from S3.
     *
     * @param storageKey storage key
     * @return true if deleted successfully
     */
    private boolean deleteFromS3(String storageKey) {
        try {
            DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                    .bucket(s3Bucket)
                    .key(storageKey)
                    .build();

            s3Client.get().deleteObject(deleteRequest);

            LOGGER.info("File deleted from S3: bucket={}, key={}", s3Bucket, storageKey);

            return true;

        } catch (Exception e) {
            LOGGER.error("Failed to delete file from S3: {}", storageKey, e);
            return false;
        }
    }

    /**
     * Checks if file exists.
     *
     * @param storageKey storage key
     * @return true if file exists
     */
    public boolean fileExists(String storageKey) {
        if (s3Enabled && s3Client.isPresent()) {
            return fileExistsInS3(storageKey);
        } else {
            return fileExistsLocally(storageKey);
        }
    }

    /**
     * Checks if file exists locally.
     *
     * @param storageKey storage key
     * @return true if file exists
     */
    private boolean fileExistsLocally(String storageKey) {
        Path filePath = Paths.get(localStoragePath, storageKey);
        return Files.exists(filePath);
    }

    /**
     * Checks if file exists in S3.
     *
     * @param storageKey storage key
     * @return true if file exists
     */
    private boolean fileExistsInS3(String storageKey) {
        try {
            HeadObjectRequest headRequest = HeadObjectRequest.builder()
                    .bucket(s3Bucket)
                    .key(storageKey)
                    .build();

            s3Client.get().headObject(headRequest);
            return true;

        } catch (NoSuchKeyException e) {
            return false;
        } catch (Exception e) {
            LOGGER.error("Error checking if file exists in S3: {}", storageKey, e);
            return false;
        }
    }

    /**
     * Generates a unique storage key.
     *
     * @param originalFilename original filename
     * @return storage key
     */
    private String generateStorageKey(String originalFilename) {
        String uuid = UUID.randomUUID().toString();
        String extension = "";

        int lastDot = originalFilename.lastIndexOf('.');
        if (lastDot > 0) {
            extension = originalFilename.substring(lastDot);
        }

        return uuid + extension;
    }

    /**
     * Calculates file checksum (MD5).
     *
     * @param inputStream file input stream
     * @return MD5 checksum
     */
    public String calculateChecksum(InputStream inputStream) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] buffer = new byte[8192];
            int read;

            while ((read = inputStream.read(buffer)) != -1) {
                md.update(buffer, 0, read);
            }

            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }

            return sb.toString();

        } catch (Exception e) {
            LOGGER.error("Error calculating checksum", e);
            return null;
        }
    }

    /**
     * Gets storage type.
     *
     * @return storage type
     */
    public String getStorageType() {
        return s3Enabled ? "s3" : "local";
    }

    /**
     * Gets storage location info.
     *
     * @return storage location
     */
    public String getStorageLocation() {
        if (s3Enabled) {
            return "S3 Bucket: " + s3Bucket;
        } else {
            return "Local Path: " + new File(localStoragePath).getAbsolutePath();
        }
    }
}
