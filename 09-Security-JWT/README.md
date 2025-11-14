# 🔐 Module 09: Security & JWT Authentication

## 🎯 Learning Objectives

By the end of this module, you will understand:

- ✅ JWT (JSON Web Token) fundamentals
- ✅ Authentication vs Authorization
- ✅ Role-based access control (RBAC)
- ✅ Token generation and validation
- ✅ Securing REST endpoints
- ✅ Testing secured applications
- ✅ Security best practices

---

## 📚 Table of Contents

1. [Security Concepts](#security-concepts)
2. [JWT Overview](#jwt-overview)
3. [Project Structure](#project-structure)
4. [Getting Started](#getting-started)
5. [API Examples](#api-examples)
6. [Testing](#testing)
7. [Best Practices](#best-practices)
8. [Troubleshooting](#troubleshooting)

---

## 🔑 Security Concepts

### Authentication vs Authorization

| Aspect | Authentication | Authorization |
|--------|----------------|-----------------|
| **Definition** | Verifying who you are | Verifying what you can do |
| **Question** | "Are you who you claim to be?" | "Are you allowed to do this?" |
| **Example** | Login with username/password | Access admin panel |
| **Mechanism** | Credentials, tokens | Roles, permissions |

### Role-Based Access Control (RBAC)

RBAC is a method of restricting system access based on user roles.

**Example Roles:**
- `ADMIN`: Full system access
- `USER`: Limited access to user resources
- `GUEST`: Read-only access

### JWT (JSON Web Token)

JWT is a compact, URL-safe means of representing claims to be transferred between two parties.

**JWT Structure:**
```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c
```

**Three Parts:**
1. **Header**: Algorithm and token type
2. **Payload**: Claims (user info, roles, etc.)
3. **Signature**: Verification signature

---

## 🏗️ Architecture Overview

### Authentication Flow

```
┌─────────────────────────────────────────────────────────────┐
│                  JWT Authentication Flow                    │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  1. Client                                                  │
│     │                                                       │
│     ├─→ POST /api/auth/login                               │
│     │   {username: "admin", password: "admin"}             │
│     │                                                       │
│     └─← 200 OK                                             │
│         {access_token: "eyJhbGc...", token_type: "Bearer"} │
│                                                             │
│  2. Client stores token                                     │
│                                                             │
│  3. Client makes authenticated request                      │
│     │                                                       │
│     ├─→ GET /api/user/profile                              │
│     │   Authorization: Bearer eyJhbGc...                   │
│     │                                                       │
│     └─← 200 OK                                             │
│         {username: "admin", roles: ["ADMIN", "USER"]}      │
│                                                             │
│  4. Server validates token                                  │
│     ├─ Verify signature                                    │
│     ├─ Check expiration                                    │
│     └─ Extract claims                                      │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### Authorization Flow

```
┌─────────────────────────────────────────────────────────────┐
│                  Role-Based Authorization                   │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  Request: GET /api/admin/users                             │
│  Token: eyJhbGc... (contains roles: ["ADMIN", "USER"])     │
│                                                             │
│  Server checks:                                             │
│  ├─ Is token valid? ✓                                      │
│  ├─ Is token expired? ✗                                    │
│  ├─ Does user have ADMIN role? ✓                           │
│  │                                                         │
│  └─→ 200 OK (Access granted)                               │
│                                                             │
│  Request: GET /api/admin/users                             │
│  Token: eyJhbGc... (contains roles: ["USER"])              │
│                                                             │
│  Server checks:                                             │
│  ├─ Is token valid? ✓                                      │
│  ├─ Is token expired? ✗                                    │
│  ├─ Does user have ADMIN role? ✗                           │
│  │                                                         │
│  └─→ 403 Forbidden (Access denied)                         │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 📁 Project Structure

```
secure-api/
├── src/
│   ├── main/
│   │   ├── java/com/learning/
│   │   │   ├── model/
│   │   │   │   ├── LoginRequest.java
│   │   │   │   └── TokenResponse.java
│   │   │   ├── service/
│   │   │   │   └── TokenService.java
│   │   │   └── resource/
│   │   │       ├── AuthResource.java
│   │   │       ├── PublicResource.java
│   │   │       ├── UserResource.java
│   │   │       └── AdminResource.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/learning/resource/
│           ├── AuthResourceTest.java
│           ├── PublicResourceTest.java
│           ├── UserResourceTest.java
│           └── AdminResourceTest.java
├── pom.xml
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+

### Installation

1. **Navigate to the project:**
```bash
cd 09-Security-JWT/secure-api
```

2. **Run in development mode:**
```bash
./mvnw quarkus:dev
```

3. **Verify the application is running:**
```bash
curl http://localhost:8080/api/public/info
```

Expected response:
```json
{
  "name": "Secure API with JWT",
  "version": "1.0.0",
  "description": "A secure REST API with JWT authentication",
  "authentication": "JWT Bearer Token"
}
```

---

## 📡 API Examples

### Public Endpoints (No Authentication Required)

#### Get API Information

```bash
curl http://localhost:8080/api/public/info
```

Response:
```json
{
  "name": "Secure API with JWT",
  "version": "1.0.0",
  "description": "A secure REST API with JWT authentication",
  "authentication": "JWT Bearer Token"
}
```

#### Get Available Endpoints

```bash
curl http://localhost:8080/api/public/endpoints
```

### Authentication

#### Login and Get JWT Token

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin"
  }'
```

Response:
```json
{
  "access_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "token_type": "Bearer",
  "expires_in": 3600,
  "user": "admin"
}
```

### Protected Endpoints (Authentication Required)

#### Get User Profile

```bash
curl -H "Authorization: Bearer <your_token>" \
  http://localhost:8080/api/user/profile
```

Response:
```json
{
  "username": "admin",
  "roles": ["ADMIN", "USER"],
  "authenticated": true
}
```

#### Get User Roles

```bash
curl -H "Authorization: Bearer <your_token>" \
  http://localhost:8080/api/user/roles
```

### Admin Endpoints (ADMIN Role Required)

#### Get All Users

```bash
curl -H "Authorization: Bearer <admin_token>" \
  http://localhost:8080/api/admin/users
```

Response:
```json
{
  "users": [
    {"username": "admin", "roles": ["ADMIN", "USER"]},
    {"username": "user", "roles": ["USER"]}
  ],
  "requestedBy": "admin"
}
```

#### Get System Statistics

```bash
curl -H "Authorization: Bearer <admin_token>" \
  http://localhost:8080/api/admin/stats
```

#### Get Audit Logs

```bash
curl -H "Authorization: Bearer <admin_token>" \
  http://localhost:8080/api/admin/audit-logs
```

---

## 🧪 Testing

### Run All Tests

```bash
./mvnw test
```

### Run Specific Test Class

```bash
./mvnw test -Dtest=AuthResourceTest
./mvnw test -Dtest=UserResourceTest
./mvnw test -Dtest=AdminResourceTest
```

### Test Coverage

**AuthResourceTest (8 tests)**
- ✅ Login with admin credentials
- ✅ Login with user credentials
- ✅ Login without username
- ✅ Login without password
- ✅ Login with invalid credentials
- ✅ Login with invalid username
- ✅ Auth service health check
- ✅ Token format validation

**PublicResourceTest (3 tests)**
- ✅ Get public info
- ✅ Get public endpoints
- ✅ Public service health check

**UserResourceTest (6 tests)**
- ✅ Get user profile (authenticated)
- ✅ Get user profile as admin
- ✅ Get user roles
- ✅ Get user profile without authentication
- ✅ Get user roles without authentication
- ✅ User service health check

**AdminResourceTest (9 tests)**
- ✅ Get all users (admin)
- ✅ Get statistics (admin)
- ✅ Get audit logs (admin)
- ✅ Get all users without admin role
- ✅ Get statistics without admin role
- ✅ Get audit logs without admin role
- ✅ Get all users without authentication
- ✅ Admin service health check

**Total: 26 tests**

---

## 🏆 Best Practices

### 1. Token Storage

**Client-side:**
```javascript
// Store token in localStorage (for web apps)
localStorage.setItem('token', response.access_token);

// Or in sessionStorage (more secure)
sessionStorage.setItem('token', response.access_token);

// Never store in cookies without HttpOnly flag
```

### 2. Token Transmission

**Always use HTTPS:**
```bash
# ✓ Correct
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...

# ✗ Incorrect - sending token in URL
GET /api/user/profile?token=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### 3. Token Expiration

```java
// Set reasonable expiration times
private static final long TOKEN_EXPIRATION_SECONDS = 3600; // 1 hour

// Implement refresh token mechanism for long-lived sessions
public String generateRefreshToken(String username) {
    // Generate token with longer expiration (e.g., 7 days)
}
```

### 4. Password Security

```java
// ✓ Correct - hash passwords
String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

// ✗ Incorrect - store plain text
String plainPassword = password;
```

### 5. Role-Based Access Control

```java
// ✓ Correct - use annotations
@RolesAllowed("ADMIN")
public Response adminOnly() {
    // Only accessible to ADMIN role
}

// ✓ Correct - check at runtime
if (securityIdentity.hasRole("ADMIN")) {
    // Perform admin action
}
```

### 6. Error Handling

```java
// ✓ Correct - generic error messages
return Response.status(401)
    .entity("Invalid username or password")
    .build();

// ✗ Incorrect - revealing information
return Response.status(401)
    .entity("User 'admin' not found in database")
    .build();
```

---

## 🔧 Configuration

### JWT Configuration (application.properties)

```properties
# JWT Issuer
mp.jwt.verify.issuer=https://quarkus-learning.io/issuer

# JWT Public Key (for verification)
mp.jwt.verify.publickey=AyM1SysPpbyDfgZld3umj1qzKObwVMkoqQ-EstJQLr_T-1qS0gZH75aKtMN3Yj0iPS4hcgUuTwjAzZr1Z9CAow

# Disable basic auth
quarkus.http.auth.basic=false

# In-memory users (for demo)
quarkus.security.users.embedded.enabled=true
quarkus.security.users.embedded.plain-text=true
quarkus.security.users.embedded.users.admin=admin
quarkus.security.users.embedded.users.user=user
quarkus.security.users.embedded.roles.admin=ADMIN,USER
quarkus.security.users.embedded.roles.user=USER
```

---

## 🐛 Troubleshooting

### Issue: "Invalid token" Error

**Symptom:** 401 Unauthorized with "Invalid token"

**Solution:**
1. Verify token is not expired
2. Check token format (should have 3 parts separated by dots)
3. Verify Authorization header format: `Bearer <token>`
4. Check JWT configuration in application.properties

### Issue: "Insufficient permissions" Error

**Symptom:** 403 Forbidden

**Solution:**
1. Verify user has required role
2. Check `@RolesAllowed` annotation
3. Verify roles are correctly assigned in login
4. Check role names match exactly (case-sensitive)

### Issue: CORS Errors

**Symptom:** CORS policy errors in browser

**Solution:**
1. Add CORS configuration to application.properties:
```properties
quarkus.http.cors=true
quarkus.http.cors.origins=http://localhost:3000
quarkus.http.cors.methods=GET,POST,PUT,DELETE
quarkus.http.cors.headers=Content-Type,Authorization
```

### Issue: Token Not Being Validated

**Symptom:** Endpoints accessible without token

**Solution:**
1. Ensure `@Authenticated` or `@RolesAllowed` annotation is present
2. Check security configuration is enabled
3. Verify JWT extension is in pom.xml

---

## 📖 Additional Resources

### Official Documentation
- [Quarkus Security Guide](https://quarkus.io/guides/security)
- [Quarkus JWT Guide](https://quarkus.io/guides/security-jwt)
- [JWT.io](https://jwt.io) - JWT debugger and documentation

### Related Modules
- [Module 04: REST Services](../04-REST-Services)
- [Module 08: Kafka Messaging](../08-Kafka-Messaging)
- [Module 10: Testing Strategies](../10-Testing-Strategies)

---

## 🎓 Quiz

1. **What does JWT stand for?**
   - A: JSON Web Token
   - B: Java Web Technology
   - C: JavaScript Web Token
   - D: JSON Web Transport

2. **How many parts does a JWT token have?**
   - A: 2
   - B: 3
   - C: 4
   - D: 5

3. **What is the difference between authentication and authorization?**
   - A: They are the same thing
   - B: Authentication verifies who you are, authorization verifies what you can do
   - C: Authorization verifies who you are, authentication verifies what you can do
   - D: They are not related

4. **What annotation is used to require a specific role?**
   - A: `@Authenticated`
   - B: `@RolesAllowed`
   - C: `@Secure`
   - D: `@Protected`

5. **What should be included in the Authorization header?**
   - A: `Authorization: <token>`
   - B: `Authorization: Bearer <token>`
   - C: `Authorization: JWT <token>`
   - D: `Authorization: Token <token>`

**Answers:** 1-A, 2-B, 3-B, 4-B, 5-B

---

## 🎯 Next Steps

After completing this module:

1. ✅ Understand JWT fundamentals
2. ✅ Implement authentication and authorization
3. ✅ Secure REST endpoints with roles
4. ✅ Test secured applications
5. ➡️ Move to [Module 10: Testing Strategies](../10-Testing-Strategies)

---

<div align="center">

**Module 09 Complete! 🎉**

[← Previous Module](../08-Kafka-Messaging) | [Next Module →](../10-Testing-Strategies)

</div>