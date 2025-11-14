# 🚀 Module 15: File Upload/Download & Storage - Implementation Guide

## 📋 Overview

This guide covers file upload, download, and storage management in Quarkus. You'll learn to handle multipart uploads, validate files, store them locally or in S3, generate thumbnails, and manage file metadata.

**Duration:** 6-8 hours
**Difficulty:** 🟡 Intermediate
**Prerequisites:** Modules 01-03 completed

---

## 🎯 What You'll Learn

- ✅ Handle multipart file uploads
- ✅ Validate file types and sizes
- ✅ Detect MIME types with Apache Tika
- ✅ Store files locally or in S3
- ✅ Generate image thumbnails
- ✅ Track download statistics
- ✅ Implement security best practices

---

## 📦 Project Structure

```
file-storage-app/
├── src/
│   ├── main/
│   │   ├── java/com/learning/
│   │   │   ├── model/
│   │   │   │   ├── FileMetadata.java        # File metadata model
│   │   │   │   └── UploadResponse.java      # Upload response
│   │   │   ├── service/
│   │   │   │   ├── StorageService.java      # Storage abstraction
│   │   │   │   └── FileManagementService.java # File operations
│   │   │   ├── validator/
│   │   │   │   └── FileValidator.java       # File validation
│   │   │   └── resource/
│   │   │       └── FileResource.java        # REST endpoints
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/learning/
│           ├── FileResourceTest.java
│           └── FileValidatorTest.java
├── storage/
│   └── uploads/                             # Local storage directory
├── pom.xml
└── IMPLEMENTATION_GUIDE.md
```

---

## 🔧 Part 1: File Upload Implementation

### Step 1: Understanding Multipart Uploads

**How it Works:**
```
Client                           Server
  |                                 |
  |-- POST /api/files/upload ------>| Parse multipart form
  |    multipart/form-data          | Extract file & metadata
  |                                 | Validate file
  |                                 | Store file
  |                                 | Generate thumbnail (if image)
  |<-- 201 Created with metadata ---|
```

### Step 2: File Metadata Model

**Location:** [src/main/java/com/learning/model/FileMetadata.java](src/main/java/com/learning/model/FileMetadata.java:1)

**Key Fields:**
```java
- id: Unique identifier (UUID)
- filename: Sanitized filename
- originalFilename: Original uploaded filename
- contentType: MIME type (detected)
- size: File size in bytes
- storageKey: Storage location identifier
- uploadedBy: User who uploaded
- uploadedAt: Upload timestamp
- downloadCount: Number of downloads
- status: UPLOADING, AVAILABLE, PROCESSING, DELETED, QUARANTINED
- thumbnailKey: Thumbnail storage key (for images)
```

**Helper Methods:**
```java
metadata.incrementDownloadCount();     // Updates stats
metadata.isImage();                    // Check if image
metadata.getHumanReadableSize();       // "2.5 MB"
```

### Step 3: File Validation

**Location:** [src/main/java/com/learning/validator/FileValidator.java](src/main/java/com/learning/validator/FileValidator.java:1)

**Validation Rules:**

1. **File Size:**
   - Maximum: 10 MB (general files)
   - Maximum: 5 MB (images)
   - Minimum: > 0 bytes

2. **Filename:**
   - No path traversal (`..`, `/`, `\`)
   - No dangerous extensions (`.exe`, `.sh`, `.bat`)
   - Max length: 255 characters

3. **Content Type:**
   - Uses Apache Tika for detection
   - Allowed images: JPEG, PNG, GIF, WebP, SVG
   - Allowed documents: PDF, Word, Excel, Text, CSV

**Usage Example:**
```java
ValidationResult result = fileValidator.validateFile(
    inputStream,
    "document.pdf",
    1024000
);

if (!result.isValid()) {
    throw new IllegalArgumentException(result.getMessage());
}

String detectedMimeType = result.getDetectedMimeType();
```

### Step 4: Storage Service

**Location:** [src/main/java/com/learning/service/StorageService.java](src/main/java/com/learning/service/StorageService.java:1)

**Features:**
- ✅ Abstraction over local and S3 storage
- ✅ Automatic storage key generation
- ✅ File existence checks
- ✅ Checksum calculation (MD5)

**Local Storage:**
```java
// Stores to: storage/uploads/<uuid>.<ext>
String storageKey = storageService.storeFile(inputStream, metadata);
```

**S3 Storage:**
```properties
storage.s3.enabled=true
storage.s3.bucket=my-bucket
quarkus.s3.endpoint-override=http://localhost:9000
quarkus.s3.aws.region=us-east-1
```

---

## 📤 Part 2: Upload Endpoint

### REST API

**Location:** [src/main/java/com/learning/resource/FileResource.java](src/main/java/com/learning/resource/FileResource.java:1)

**Upload Endpoint:**
```http
POST /api/files/upload
Content-Type: multipart/form-data

Parameters:
- file: The file to upload (required)
- uploadedBy: Username (optional, defaults to "anonymous")
```

**cURL Example:**
```bash
curl -X POST http://localhost:8080/api/files/upload \
  -F "file=@document.pdf" \
  -F "uploadedBy=john"
```

**Response:**
```json
{
  "success": true,
  "message": "File uploaded successfully",
  "fileMetadata": {
    "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "filename": "document.pdf",
    "originalFilename": "My Document.pdf",
    "contentType": "application/pdf",
    "size": 1024000,
    "uploadedBy": "john",
    "uploadedAt": "2025-01-13T10:30:00",
    "status": "AVAILABLE"
  },
  "downloadUrl": "/api/files/download/a1b2c3d4-...",
  "thumbnailUrl": null
}
```

---

## 📥 Part 3: Download Endpoint

### Download Options

**1. Download as Attachment:**
```http
GET /api/files/download/{fileId}
```

Forces browser to download the file with original filename.

**cURL Example:**
```bash
curl -O -J http://localhost:8080/api/files/download/{fileId}
```

**2. View Inline (Images, PDFs):**
```http
GET /api/files/view/{fileId}
```

Displays file in browser without downloading.

**HTML Example:**
```html
<img src="/api/files/view/{fileId}" alt="Preview">
<iframe src="/api/files/view/{fileId}"></iframe>
```

---

## 🖼️ Part 4: Image Thumbnail Generation

### How It Works

**Location:** [src/main/java/com/learning/service/FileManagementService.java](src/main/java/com/learning/service/FileManagementService.java:1) (line 134)

**Process:**
1. Detect if file is an image
2. Generate 200x200 thumbnail using Thumbnailator
3. Convert to JPEG format
4. Store thumbnail separately
5. Link thumbnail key to metadata

**Automatic Thumbnail:**
```java
if (metadata.isImage()) {
    String thumbnailKey = generateThumbnail(inputStream, metadata);
    metadata.setThumbnailKey(thumbnailKey);
}
```

**Access Thumbnail:**
```http
GET /api/files/thumbnail/{fileId}
```

---

## 🔐 Part 5: Security Best Practices

### 1. File Validation

**Prevent Malicious Uploads:**
```java
// Blocked extensions
"exe", "bat", "cmd", "sh", "ps1", "vbs", "jar", "dll", "so"

// Path traversal prevention
if (filename.contains("..")) {
    return ValidationResult.error("Invalid filename");
}
```

### 2. MIME Type Detection

**Don't Trust Client:**
```java
// Uses Apache Tika to detect actual content type
String detectedType = tika.detect(inputStream, filename);

// Compare with allowed types
if (!ALLOWED_TYPES.contains(detectedType)) {
    return ValidationResult.error("File type not allowed");
}
```

### 3. File Size Limits

**Configuration:**
```properties
# Maximum request body size
quarkus.http.limits.max-body-size=20M

# Validate in code
if (size > MAX_FILE_SIZE) {
    throw new IllegalArgumentException("File too large");
}
```

### 4. Storage Key Generation

**Prevent Collisions and Exploits:**
```java
// Use UUID instead of original filename
String storageKey = UUID.randomUUID() + extension;
// Example: a1b2c3d4-e5f6-7890-abcd-ef1234567890.pdf
```

---

## 📊 Part 6: File Management

### List All Files

```bash
curl http://localhost:8080/api/files
```

**Response:**
```json
{
  "files": [
    {
      "id": "...",
      "filename": "document.pdf",
      "size": 1024000,
      "uploadedBy": "john",
      "downloadCount": 5
    }
  ],
  "totalFiles": 1
}
```

### List Files by User

```bash
curl http://localhost:8080/api/files/user/john
```

### Get File Metadata

```bash
curl http://localhost:8080/api/files/{fileId}/metadata
```

### Delete File

```bash
curl -X DELETE http://localhost:8080/api/files/{fileId}
```

### Storage Statistics

```bash
curl http://localhost:8080/api/files/stats
```

**Response:**
```json
{
  "totalFiles": 42,
  "totalSize": 52428800,
  "totalSizeHumanReadable": "50.0 MB",
  "totalDownloads": 150,
  "storageType": "local",
  "storageLocation": "Local Path: /path/to/storage/uploads"
}
```

---

## ☁️ Part 7: S3 Storage Configuration

### Using MinIO (S3-Compatible)

**1. Start MinIO with Docker:**
```bash
docker run -d \
  -p 9000:9000 \
  -p 9001:9001 \
  --name minio \
  -e MINIO_ROOT_USER=minioadmin \
  -e MINIO_ROOT_PASSWORD=minioadmin \
  minio/minio server /data --console-address ":9001"
```

**2. Access MinIO Console:**
```
http://localhost:9001
Login: minioadmin / minioadmin
```

**3. Create Bucket:**
- Click "Buckets" → "Create Bucket"
- Name: `quarkus-files`
- Click "Create"

**4. Configure Application:**
```properties
storage.s3.enabled=true
storage.s3.bucket=quarkus-files
quarkus.s3.endpoint-override=http://localhost:9000
quarkus.s3.path-style-access=true
quarkus.s3.aws.region=us-east-1
quarkus.s3.aws.credentials.type=static
quarkus.s3.aws.credentials.static-provider.access-key-id=minioadmin
quarkus.s3.aws.credentials.static-provider.secret-access-key=minioadmin
```

**5. Test Upload:**
```bash
curl -X POST http://localhost:8080/api/files/upload \
  -F "file=@test.jpg" \
  -F "uploadedBy=testuser"
```

Files will now be stored in MinIO!

### Using AWS S3

**Configuration:**
```properties
storage.s3.enabled=true
storage.s3.bucket=my-production-bucket
quarkus.s3.aws.region=us-east-1
quarkus.s3.aws.credentials.type=default
# Uses AWS credentials from environment or ~/.aws/credentials
```

---

## 🧪 Part 8: Testing

### Running Tests

```bash
# Run all tests
./mvnw clean test

# Run specific test
./mvnw test -Dtest=FileResourceTest

# Run with coverage
./mvnw clean verify
```

### Manual Testing

#### 1. Start Application
```bash
./mvnw quarkus:dev
```

#### 2. Upload File
```bash
curl -X POST http://localhost:8080/api/files/upload \
  -F "file=@test.pdf" \
  -F "uploadedBy=john" \
  -v
```

#### 3. List Files
```bash
curl http://localhost:8080/api/files | jq
```

#### 4. Download File
```bash
# Get file ID from list response
FILE_ID="a1b2c3d4-..."

curl -O -J http://localhost:8080/api/files/download/$FILE_ID
```

#### 5. View File Metadata
```bash
curl http://localhost:8080/api/files/$FILE_ID/metadata | jq
```

#### 6. Delete File
```bash
curl -X DELETE http://localhost:8080/api/files/$FILE_ID
```

### Testing with HTML Form

**Create test.html:**
```html
<!DOCTYPE html>
<html>
<head>
    <title>File Upload Test</title>
</head>
<body>
    <h1>File Upload</h1>
    <form id="uploadForm">
        <input type="file" id="fileInput" required>
        <input type="text" id="username" placeholder="Your name" required>
        <button type="submit">Upload</button>
    </form>
    <div id="result"></div>

    <script>
        document.getElementById('uploadForm').onsubmit = async (e) => {
            e.preventDefault();

            const formData = new FormData();
            formData.append('file', document.getElementById('fileInput').files[0]);
            formData.append('uploadedBy', document.getElementById('username').value);

            const response = await fetch('http://localhost:8080/api/files/upload', {
                method: 'POST',
                body: formData
            });

            const result = await response.json();
            document.getElementById('result').innerHTML =
                `<pre>${JSON.stringify(result, null, 2)}</pre>`;
        };
    </script>
</body>
</html>
```

---

## 🎯 Part 9: Advanced Features

### 1. File Quota Management

**Implementation:**
```java
@ApplicationScoped
public class QuotaService {
    private static final long MAX_USER_QUOTA = 100 * 1024 * 1024; // 100 MB

    public boolean checkQuota(String user, long fileSize) {
        long currentUsage = calculateUserUsage(user);
        return (currentUsage + fileSize) <= MAX_USER_QUOTA;
    }

    private long calculateUserUsage(String user) {
        return fileManagementService.getFilesByUser(user).values().stream()
            .mapToLong(FileMetadata::getSize)
            .sum();
    }
}
```

### 2. File Expiration

**Scheduled Cleanup:**
```java
@ApplicationScoped
public class CleanupService {
    @Scheduled(cron = "0 0 2 * * ?") // Daily at 2 AM
    public void cleanupOldFiles() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(30);

        fileManagementService.listFiles().values().stream()
            .filter(m -> m.getUploadedAt().isBefore(cutoff))
            .filter(m -> m.getDownloadCount() == 0)
            .forEach(m -> fileManagementService.deleteFile(m.getId()));
    }
}
```

### 3. Virus Scanning (ClamAV)

**Integration:**
```java
@ApplicationScoped
public class VirusScanService {
    public boolean scanFile(InputStream inputStream) throws IOException {
        // Connect to ClamAV daemon
        ClamAVClient client = new ClamAVClient("localhost", 3310);

        byte[] reply = client.scan(inputStream);
        return ClamAVClient.isCleanReply(reply);
    }
}
```

### 4. Pre-signed URLs (S3)

**Generate Temporary Download Links:**
```java
public String generatePresignedUrl(String storageKey, int expirationMinutes) {
    GetObjectRequest getObjectRequest = GetObjectRequest.builder()
        .bucket(s3Bucket)
        .key(storageKey)
        .build();

    GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
        .signatureDuration(Duration.ofMinutes(expirationMinutes))
        .getObjectRequest(getObjectRequest)
        .build();

    PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(presignRequest);
    return presignedRequest.url().toString();
}
```

---

## 🐛 Troubleshooting

### Issue 1: File Upload Fails with 413

**Symptoms:** Request Entity Too Large

**Solution:** Increase body size limit
```properties
quarkus.http.limits.max-body-size=50M
```

### Issue 2: Unsupported Media Type

**Symptoms:** 415 error when uploading

**Solution:** Configure multipart content types
```properties
quarkus.resteasy.reactive.multipart.file-content-types=*
```

### Issue 3: S3 Connection Timeout

**Symptoms:** Cannot connect to S3/MinIO

**Solution:** Check endpoint configuration
```bash
# Test MinIO connection
curl http://localhost:9000/minio/health/live

# Verify bucket exists
aws s3 ls --endpoint-url http://localhost:9000
```

### Issue 4: Thumbnail Generation Fails

**Symptoms:** Images upload but no thumbnail

**Solution:** Check image format support
```java
// Supported formats: JPEG, PNG, GIF, BMP, WBMP
// If format not supported, thumbnail generation is skipped
```

### Issue 5: Out of Memory with Large Files

**Symptoms:** Application crashes with OOM

**Solution:** Use streaming instead of loading entire file
```java
// Don't do this:
byte[] fileBytes = inputStream.readAllBytes();

// Do this instead:
Files.copy(inputStream, targetPath);
```

---

## 📚 Additional Resources

- [Quarkus RESTEasy Reactive Guide](https://quarkus.io/guides/resteasy-reactive)
- [Apache Tika Documentation](https://tika.apache.org/)
- [AWS S3 Java SDK v2](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/home.html)
- [Thumbnailator Library](https://github.com/coobird/thumbnailator)
- [MinIO Documentation](https://min.io/docs/minio/linux/index.html)

---

## 🎉 Conclusion

You've successfully implemented:
- ✅ Multipart file upload with validation
- ✅ MIME type detection and security checks
- ✅ Local and S3-compatible storage
- ✅ Image thumbnail generation
- ✅ File download with statistics
- ✅ Complete file management API
- ✅ Comprehensive tests

**Next Steps:**
1. Add database persistence for metadata
2. Implement file sharing with permissions
3. Add image transformation (resize, crop, filters)
4. Integrate CDN for file delivery
5. Add file versioning

---

**Last Updated:** 2025-01-13
**Module:** 15 - File Upload/Download & Storage
**Status:** Complete ✅
