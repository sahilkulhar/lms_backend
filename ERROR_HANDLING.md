# Error Handling Guide

## Standard Error Response Format

All errors return this JSON structure:
```json
{
    "timestamp": "2026-01-22 17:30:45",
    "status": 400,
    "error": "Bad Request",
    "message": "Validation failed",
    "path": "/api/courses",
    "validationErrors": {
        "title": "Title is required",
        "courseCode": "Course code is required"
    }
}
```

## HTTP Status Codes

### Success Codes
- `200 OK` - Request successful
- `201 Created` - Resource created
- `204 No Content` - Successful deletion

### Client Error Codes
- `400 Bad Request` - Invalid input/validation error
- `401 Unauthorized` - Authentication required
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource doesn't exist
- `409 Conflict` - Resource conflict (duplicate)
- `413 Payload Too Large` - File too large

### Server Error Codes
- `500 Internal Server Error` - Unexpected error

## Common Error Scenarios

### 1. Validation Errors (400)
```json
{
    "status": 400,
    "message": "Validation failed",
    "validationErrors": {
        "email": "Email should be valid",
        "password": "Password must be at least 6 characters"
    }
}
```

### 2. Authentication Error (401)
```json
{
    "status": 401,
    "message": "Invalid email or password"
}
```

### 3. Authorization Error (403)
```json
{
    "status": 403,
    "message": "You do not have permission to access this resource"
}
```

### 4. Resource Not Found (404)
```json
{
    "status": 404,
    "message": "Course not found"
}
```

### 5. Conflict Error (409)
```json
{
    "status": 409,
    "message": "Email already registered"
}
```

### 6. File Upload Error (413)
```json
{
    "status": 413,
    "message": "File size exceeds maximum allowed size"
}
```

### 7. Security Violation (403)
```json
{
    "status": 403,
    "message": "Path traversal attempt detected"
}
```

## Error Logging

All errors are logged with appropriate levels:

- `WARN` - Client errors (4xx) - validation, not found, etc.
- `ERROR` - Server errors (5xx) - unexpected exceptions
- `ERROR` - Security violations

## Custom Exceptions

### BadRequestException
```java
throw new BadRequestException("Invalid input data");
```

### ResourceNotFoundException
```java
throw new ResourceNotFoundException("User not found");
```

### ConflictException
```java
throw new ConflictException("Email already exists");
```

### UnauthorizedException
```java
throw new UnauthorizedException("Invalid credentials");
```

### ForbiddenException
```java
throw new ForbiddenException("Access denied");
```

## Best Practices

1. ✅ Always return meaningful error messages
2. ✅ Never expose stack traces to clients
3. ✅ Log all errors for debugging
4. ✅ Use appropriate HTTP status codes
5. ✅ Include request path in error response
6. ✅ Provide validation details for form errors
7. ✅ Handle security exceptions carefully