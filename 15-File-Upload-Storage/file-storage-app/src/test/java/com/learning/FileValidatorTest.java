package com.learning;

import com.learning.validator.FileValidator;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for FileValidator.
 */
@QuarkusTest
class FileValidatorTest {

    @Inject
    FileValidator fileValidator;

    @Test
    void testValidateSize_Valid() {
        FileValidator.ValidationResult result = fileValidator.validateSize(1024 * 1024); // 1 MB
        assertThat(result.isValid()).isTrue();
    }

    @Test
    void testValidateSize_TooLarge() {
        FileValidator.ValidationResult result = fileValidator.validateSize(20 * 1024 * 1024); // 20 MB
        assertThat(result.isValid()).isFalse();
        assertThat(result.getMessage()).contains("exceeds maximum");
    }

    @Test
    void testValidateSize_Empty() {
        FileValidator.ValidationResult result = fileValidator.validateSize(0);
        assertThat(result.isValid()).isFalse();
        assertThat(result.getMessage()).contains("empty");
    }

    @Test
    void testValidateFilename_Valid() {
        FileValidator.ValidationResult result = fileValidator.validateFilename("document.pdf");
        assertThat(result.isValid()).isTrue();
    }

    @Test
    void testValidateFilename_PathTraversal() {
        FileValidator.ValidationResult result = fileValidator.validateFilename("../etc/passwd");
        assertThat(result.isValid()).isFalse();
        assertThat(result.getMessage()).contains("path characters");
    }

    @Test
    void testValidateFilename_DangerousExtension() {
        FileValidator.ValidationResult result = fileValidator.validateFilename("virus.exe");
        assertThat(result.isValid()).isFalse();
        assertThat(result.getMessage()).contains("not allowed");
    }

    @Test
    void testValidateFilename_TooLong() {
        String longFilename = "a".repeat(300) + ".txt";
        FileValidator.ValidationResult result = fileValidator.validateFilename(longFilename);
        assertThat(result.isValid()).isFalse();
        assertThat(result.getMessage()).contains("too long");
    }

    @Test
    void testValidateFilename_Empty() {
        FileValidator.ValidationResult result = fileValidator.validateFilename("");
        assertThat(result.isValid()).isFalse();
        assertThat(result.getMessage()).contains("required");
    }

    @Test
    void testIsImage() {
        assertThat(fileValidator.isImage("image/jpeg")).isTrue();
        assertThat(fileValidator.isImage("image/png")).isTrue();
        assertThat(fileValidator.isImage("application/pdf")).isFalse();
    }

    @Test
    void testValidateContentType_TextFile() {
        String content = "This is a text file";
        InputStream inputStream = new ByteArrayInputStream(content.getBytes());

        FileValidator.ValidationResult result = fileValidator.validateContentType(
                inputStream, "test.txt");

        assertThat(result.isValid()).isTrue();
        assertThat(result.getDetectedMimeType()).contains("text");
    }
}
