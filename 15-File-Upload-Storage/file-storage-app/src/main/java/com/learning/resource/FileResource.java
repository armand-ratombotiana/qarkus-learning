package com.learning.resource;

import com.learning.model.FileMetadata;
import com.learning.model.UploadResponse;
import com.learning.service.FileManagementService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;
import org.jboss.resteasy.reactive.MultipartForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.file.Files;
import java.util.Map;

/**
 * REST resource for file upload and download operations.
 */
@Path("/api/files")
public class FileResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileResource.class);

    @Inject
    FileManagementService fileManagementService;

    /**
     * Multipart form for file upload.
     */
    public static class UploadForm {
        @FormParam("file")
        public FileUpload file;

        @FormParam("uploadedBy")
        public String uploadedBy;
    }

    /**
     * Uploads a file.
     *
     * @param form upload form with file
     * @return upload response
     */
    @POST
    @Path("/upload")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response uploadFile(@MultipartForm UploadForm form) {
        try {
            if (form.file == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(UploadResponse.error("No file provided"))
                        .build();
            }

            String filename = form.file.fileName();
            long size = form.file.size();
            String uploadedBy = form.uploadedBy != null ? form.uploadedBy : "anonymous";

            LOGGER.info("Received file upload request: filename={}, size={}, user={}",
                    filename, size, uploadedBy);

            // Read file content
            InputStream inputStream = Files.newInputStream(form.file.uploadedFile());

            // Upload file
            FileMetadata metadata = fileManagementService.uploadFile(inputStream, filename, size, uploadedBy);

            // Create response
            UploadResponse response = UploadResponse.success(metadata);
            response.setDownloadUrl("/api/files/download/" + metadata.getId());

            if (metadata.getThumbnailKey() != null) {
                response.setThumbnailUrl("/api/files/thumbnail/" + metadata.getId());
            }

            return Response.status(Response.Status.CREATED)
                    .entity(response)
                    .build();

        } catch (IllegalArgumentException e) {
            LOGGER.warn("File upload validation failed: {}", e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(UploadResponse.error(e.getMessage()))
                    .build();

        } catch (Exception e) {
            LOGGER.error("File upload failed", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(UploadResponse.error("File upload failed: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * Downloads a file.
     *
     * @param fileId file ID
     * @return file content
     */
    @GET
    @Path("/download/{fileId}")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response downloadFile(@PathParam("fileId") String fileId) {
        try {
            FileMetadata metadata = fileManagementService.getFileMetadata(fileId);

            if (metadata == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("error", "File not found"))
                        .build();
            }

            InputStream inputStream = fileManagementService.downloadFile(fileId);

            StreamingOutput stream = output -> {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    output.write(buffer, 0, bytesRead);
                }
                inputStream.close();
            };

            return Response.ok(stream)
                    .header("Content-Disposition", "attachment; filename=\"" + metadata.getOriginalFilename() + "\"")
                    .header("Content-Type", metadata.getContentType())
                    .build();

        } catch (Exception e) {
            LOGGER.error("File download failed: {}", fileId, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity(Map.of("error", "File download failed"))
                        .build();
        }
    }

    /**
     * Views a file inline (for images, PDFs).
     *
     * @param fileId file ID
     * @return file content
     */
    @GET
    @Path("/view/{fileId}")
    public Response viewFile(@PathParam("fileId") String fileId) {
        try {
            FileMetadata metadata = fileManagementService.getFileMetadata(fileId);

            if (metadata == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(Map.of("error", "File not found"))
                        .build();
            }

            InputStream inputStream = fileManagementService.downloadFile(fileId);

            StreamingOutput stream = output -> {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    output.write(buffer, 0, bytesRead);
                }
                inputStream.close();
            };

            return Response.ok(stream)
                    .header("Content-Type", metadata.getContentType())
                    .build();

        } catch (Exception e) {
            LOGGER.error("File view failed: {}", fileId, e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "File view failed"))
                    .build();
        }
    }

    /**
     * Gets file metadata.
     *
     * @param fileId file ID
     * @return file metadata
     */
    @GET
    @Path("/{fileId}/metadata")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getFileMetadata(@PathParam("fileId") String fileId) {
        FileMetadata metadata = fileManagementService.getFileMetadata(fileId);

        if (metadata == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "File not found"))
                    .build();
        }

        return Response.ok(metadata).build();
    }

    /**
     * Deletes a file.
     *
     * @param fileId file ID
     * @return deletion result
     */
    @DELETE
    @Path("/{fileId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteFile(@PathParam("fileId") String fileId) {
        boolean deleted = fileManagementService.deleteFile(fileId);

        if (deleted) {
            return Response.ok(Map.of(
                    "success", true,
                    "message", "File deleted successfully"
            )).build();
        } else {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "File not found or already deleted"))
                    .build();
        }
    }

    /**
     * Lists all files.
     *
     * @return list of all file metadata
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response listFiles() {
        Map<String, FileMetadata> files = fileManagementService.listFiles();

        return Response.ok(Map.of(
                "files", files.values(),
                "totalFiles", files.size()
        )).build();
    }

    /**
     * Lists files by user.
     *
     * @param uploadedBy uploader username
     * @return list of user's files
     */
    @GET
    @Path("/user/{uploadedBy}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response listFilesByUser(@PathParam("uploadedBy") String uploadedBy) {
        Map<String, FileMetadata> files = fileManagementService.getFilesByUser(uploadedBy);

        return Response.ok(Map.of(
                "files", files.values(),
                "totalFiles", files.size(),
                "uploadedBy", uploadedBy
        )).build();
    }

    /**
     * Gets storage statistics.
     *
     * @return storage stats
     */
    @GET
    @Path("/stats")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getStorageStats() {
        Map<String, Object> stats = fileManagementService.getStorageStats();
        return Response.ok(stats).build();
    }

    /**
     * Health check endpoint.
     *
     * @return health status
     */
    @GET
    @Path("/health")
    @Produces(MediaType.APPLICATION_JSON)
    public Response health() {
        return Response.ok(Map.of(
                "status", "UP",
                "service", "file-storage",
                "timestamp", System.currentTimeMillis()
        )).build();
    }
}
