# File Upload Security Guide

## Security Features Implemented

### 1. File Type Validation
- ✅ Whitelist of allowed file extensions
- ✅ MIME type validation
- ✅ Blocks dangerous executable files (.exe, .bat, .sh, etc.)

### 2. File Size Limits
- Documents: 10 MB max
- Images: 5 MB max
- Archives: 50 MB max

### 3. Path Traversal Protection
- ✅ Blocks `../` in filenames
- ✅ Validates file paths stay within upload directory
- ✅ Normalizes paths before access

### 4. Filename Sanitization
- ✅ Removes special characters
- ✅ Generates unique UUID-based filenames
- ✅ Limits filename length to 255 characters

### 5. File Integrity
- ✅ Calculates SHA-256 hash
- ✅ Verifies file exists before download

### 6. Access Control
- ✅ Authentication required for all file operations
- ✅ Only INSTRUCTOR/ADMIN can delete files
- ✅ Users can only access their own files

## Allowed File Types

### Documents
- PDF (.pdf)
- Word (.doc, .docx)
- Text (.txt, .rtf)

### Images
- JPEG (.jpg, .jpeg)
- PNG (.png)
- GIF (.gif)
- SVG (.svg)

### Spreadsheets
- Excel (.xls, .xlsx)
- CSV (.csv)

### Presentations
- PowerPoint (.ppt, .pptx)

### Archives
- ZIP (.zip)
- RAR (.rar)

### Code Files
- Java, Python, JavaScript, HTML, CSS, JSON, XML

## Blocked File Types

❌ Executables: .exe, .bat, .cmd, .sh, .ps1
❌ Scripts: .vbs, .jar, .com
❌ Installers: .msi, .deb, .rpm, .dmg, .apk
❌ Libraries: .dll, .so, .dylib

## Usage Examples

### Upload File
```bash
POST /api/files/upload
Content-Type: multipart/form-data

file: [select file]
userId: 1
category: ASSIGNMENT_ATTACHMENT
relatedEntityId: 5
```

### Download File
```bash
GET /api/files/{id}/download
Headers: Authorization: Bearer <token>
```

## Security Best Practices

1. ✅ Never trust client-provided MIME types alone
2. ✅ Always validate file content, not just extension
3. ✅ Store files outside web root
4. ✅ Use unique filenames to prevent overwriting
5. ✅ Implement virus scanning in production
6. ✅ Log all file operations for auditing
7. ✅ Set proper file permissions on upload directory
8. ✅ Use HTTPS for file transfers

## Production Recommendations

### 1. Add Virus Scanning
Integrate ClamAV or similar:
```java
// Add virus scanning before saving
scanFileForViruses(file);
```

### 2. Use Cloud Storage
Replace local storage with AWS S3, Azure Blob, or Google Cloud Storage

### 3. Add Rate Limiting
Limit uploads per user per hour to prevent abuse

### 4. Implement Quotas
Set storage quotas per user or per course

### 5. Add File Encryption
Encrypt sensitive files at rest

### 6. Set Up CDN
Use CloudFront or similar for file delivery

## Troubleshooting

### File Upload Fails
1. Check file size limits
2. Verify file type is allowed
3. Check disk space on server
4. Verify upload directory permissions

### Security Errors
- "Path traversal attempt": Filename contains `../`
- "File type not allowed": Extension or MIME type blocked
- "File too large": Exceeds size limit for file type
```

---

## 🧪 **6.6: Test File Upload Security**

### **Test 1: Upload Valid File**
```
POST http://localhost:8080/api/files/upload
Headers: Authorization: Bearer <token>
Body (form-data):
- file: [select a PDF file]
- userId: 1
- category: COURSE_MATERIAL
- relatedEntityId: 1
```

**Expected**: `201 Created`

### **Test 2: Try to Upload Executable (Should Fail)**
```
POST http://localhost:8080/api/files/upload
Body (form-data):
- file: [select an .exe file]
- userId: 1
- category: COURSE_MATERIAL
```

**Expected**: `403 Forbidden` with error "File type not allowed"

### **Test 3: Try Path Traversal (Should Fail)**
Rename a file to: `../../evil.pdf`

**Expected**: `403 Forbidden` with "path traversal attempt detected"

### **Test 4: Try Large File (Should Fail)**
Upload a file > 10MB

**Expected**: `400 Bad Request` with "File too large"

### **Test 5: Download File**
```
GET http://localhost:8080/api/files/1/download
Headers: Authorization: Bearer <token>