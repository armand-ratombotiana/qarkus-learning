package com.learning;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.io.File;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Tests for FileResource.
 */
@QuarkusTest
class FileResourceTest {

    @Test
    void testHealthCheck() {
        given()
                .when().get("/api/files/health")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("status", equalTo("UP"))
                .body("service", equalTo("file-storage"));
    }

    @Test
    void testListFiles() {
        given()
                .when().get("/api/files")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("files", notNullValue())
                .body("totalFiles", greaterThanOrEqualTo(0));
    }

    @Test
    void testGetStorageStats() {
        given()
                .when().get("/api/files/stats")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("totalFiles", greaterThanOrEqualTo(0))
                .body("totalSize", greaterThanOrEqualTo(0))
                .body("storageType", notNullValue());
    }

    @Test
    void testGetFileMetadataNotFound() {
        given()
                .when().get("/api/files/nonexistent-id/metadata")
                .then()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body("error", containsString("File not found"));
    }

    @Test
    void testDeleteFileNotFound() {
        given()
                .when().delete("/api/files/nonexistent-id")
                .then()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body("error", containsString("File not found"));
    }

    @Test
    void testListFilesByUser() {
        given()
                .when().get("/api/files/user/testuser")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("files", notNullValue())
                .body("uploadedBy", equalTo("testuser"));
    }

    @Test
    void testDownloadFileNotFound() {
        given()
                .when().get("/api/files/download/nonexistent-id")
                .then()
                .statusCode(404);
    }
}
