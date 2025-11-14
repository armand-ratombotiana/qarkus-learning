package com.learning.model;

/**
 * Response model for file uploads.
 */
public class UploadResponse {

    private boolean success;
    private String message;
    private FileMetadata fileMetadata;
    private String downloadUrl;
    private String thumbnailUrl;

    public UploadResponse() {
    }

    public UploadResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public UploadResponse(boolean success, String message, FileMetadata fileMetadata) {
        this.success = success;
        this.message = message;
        this.fileMetadata = fileMetadata;
    }

    // Static factory methods
    public static UploadResponse success(FileMetadata metadata) {
        UploadResponse response = new UploadResponse(true, "File uploaded successfully", metadata);
        return response;
    }

    public static UploadResponse error(String message) {
        return new UploadResponse(false, message);
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public FileMetadata getFileMetadata() {
        return fileMetadata;
    }

    public void setFileMetadata(FileMetadata fileMetadata) {
        this.fileMetadata = fileMetadata;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }
}
