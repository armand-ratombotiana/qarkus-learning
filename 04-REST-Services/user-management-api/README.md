# Module 04: REST Services & CRUD API

Complete implementation of a RESTful User Management API demonstrating professional REST API development patterns.

## 🎯 Learning Objectives

- Build complete CRUD operations with proper HTTP methods
- Implement Bean Validation for request validation
- Create global exception handling
- Generate OpenAPI/Swagger documentation
- Implement pagination and filtering
- Use proper HTTP status codes
- Create DTOs for request/response separation

## 📦 Project Structure

```
user-management-api/
├── src/main/java/com/learning/
│   ├── model/
│   │   └── User.java                    # User entity with validation
│   ├── dto/
│   │   ├── UserCreateRequest.java       # Create user DTO
│   │   ├── UserUpdateRequest.java       # Update user DTO
│   │   └── PagedResponse.java           # Pagination wrapper
│   ├── repository/
│   │   └── UserRepository.java          # In-memory repository
│   ├── service/
│   │   └── UserService.java             # Business logic
│   ├── resource/
│   │   └── UserResource.java            # REST endpoints
│   └── exception/
│       ├── UserNotFoundException.java    # Custom exception
│       ├── DuplicateUserException.java  # Duplicate exception
│       ├── ErrorResponse.java           # Error format
│       └── GlobalExceptionHandler.java  # Exception mapper
└── src/test/java/com/learning/
    ├── UserResourceTest.java            # 18 endpoint tests
    ├── ValidationTest.java              # 5 validation tests
    └── OpenAPITest.java                 # 2 OpenAPI tests
```

## 🚀 Quick Start

### Build and Run

```bash
cd 04-REST-Services/user-management-api

# Run in dev mode
mvnw.cmd quarkus:dev    # Windows
./mvnw quarkus:dev       # Linux/Mac

# Run tests
mvnw.cmd test           # Windows
./mvnw test              # Linux/Mac
```

### Access the API

- **API Base URL**: http://localhost:8080/api/users
- **Swagger UI**: http://localhost:8080/swagger-ui
- **OpenAPI Spec**: http://localhost:8080/openapi

## 📚 Key Concepts

### 1. REST API Design

```java
@Path("/api/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

    @POST                          // Create: POST /api/users
    @GET @Path("/{id}")           // Read:   GET /api/users/1
    @PUT @Path("/{id}")           // Update: PUT /api/users/1
    @DELETE @Path("/{id}")        // Delete: DELETE /api/users/1
}
```

**HTTP Status Codes:**
- `201 Created` - Resource created successfully
- `200 OK` - Request successful
- `204 No Content` - Successful deletion
- `404 Not Found` - Resource not found
- `409 Conflict` - Duplicate resource
- `422 Unprocessable Entity` - Validation failed

### 2. Bean Validation

```java
public class UserCreateRequest {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50)
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotNull(message = "Age is required")
    @Min(value = 18, message = "Age must be at least 18")
    @Max(value = 150, message = "Age must be less than 150")
    private Integer age;
}
```

**Validation Annotations:**
- `@NotNull` - Value cannot be null
- `@NotBlank` - String cannot be blank
- `@Size(min, max)` - String/Collection size
- `@Min/@Max` - Number range
- `@Email` - Valid email format
- `@Pattern(regexp)` - Regex validation

### 3. Global Exception Handling

```java
@Provider
public class GlobalExceptionHandler implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(Exception exception) {
        if (exception instanceof UserNotFoundException) {
            return Response.status(404)
                .entity(new ErrorResponse(404, "Not Found", exception.getMessage()))
                .build();
        }

        if (exception instanceof ConstraintViolationException) {
            // Extract validation errors
            List<ValidationError> errors = extractErrors(exception);
            return Response.status(422)
                .entity(new ErrorResponse(422, "Validation Failed", errors))
                .build();
        }

        // Handle other exceptions...
    }
}
```

**Error Response Format:**
```json
{
  "status": 422,
  "error": "Validation Failed",
  "message": "Request validation failed",
  "timestamp": "2024-01-15T10:30:00",
  "validationErrors": [
    {
      "field": "age",
      "message": "Age must be at least 18"
    },
    {
      "field": "email",
      "message": "Email must be valid"
    }
  ]
}
```

### 4. DTOs (Data Transfer Objects)

**Why use DTOs?**
- Separate API contract from internal model
- Control what data is exposed
- Different validation rules for create/update
- Version API without changing domain model

```java
// Create DTO - all fields required
public class UserCreateRequest {
    @NotBlank private String username;
    @NotBlank private String email;
    @NotNull private Integer age;
}

// Update DTO - all fields optional
public class UserUpdateRequest {
    private String email;     // Only update if provided
    private Integer age;      // Only update if provided
}
```

### 5. Pagination

```java
@GET
public Response getAllUsers(
    @QueryParam("page") @DefaultValue("-1") int page,
    @QueryParam("size") @DefaultValue("10") int size
) {
    if (page >= 0) {
        PagedResponse<User> pagedUsers = userService.getAllUsers(page, size);
        return Response.ok(pagedUsers).build();
    }
    return Response.ok(userService.getAllUsers()).build();
}
```

**Paginated Response:**
```json
{
  "data": [...],
  "page": 0,
  "pageSize": 10,
  "totalElements": 25,
  "totalPages": 3
}
```

### 6. Filtering and Search

```java
@GET
public Response getAllUsers(
    @QueryParam("role") String role,
    @QueryParam("status") String status,
    @QueryParam("name") String name
) {
    if (role != null) {
        return Response.ok(userService.getUsersByRole(role)).build();
    }
    if (name != null) {
        return Response.ok(userService.searchUsersByName(name)).build();
    }
    // ...
}
```

### 7. OpenAPI Documentation

```java
@Tag(name = "User Management", description = "Operations for managing users")
public class UserResource {

    @POST
    @Operation(
        summary = "Create a new user",
        description = "Creates a new user with the provided information"
    )
    @APIResponse(responseCode = "201", description = "User created successfully")
    @APIResponse(responseCode = "409", description = "User already exists")
    @APIResponse(responseCode = "422", description = "Validation failed")
    public Response createUser(@Valid UserCreateRequest request) {
        // ...
    }
}
```

## 🧪 API Examples

### Create User

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "email": "john@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "age": 30,
    "role": "USER"
  }'
```

**Response (201 Created):**
```json
{
  "id": 4,
  "username": "johndoe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "age": 30,
  "role": "USER",
  "status": "ACTIVE",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

### Get User by ID

```bash
curl http://localhost:8080/api/users/1
```

**Response (200 OK):**
```json
{
  "id": 1,
  "username": "alice",
  "email": "alice@example.com",
  "firstName": "Alice",
  "lastName": "Smith",
  "age": 28,
  "role": "USER",
  "status": "ACTIVE"
}
```

### Get All Users (Paginated)

```bash
curl "http://localhost:8080/api/users?page=0&size=10"
```

### Filter by Role

```bash
curl "http://localhost:8080/api/users?role=ADMIN"
```

### Search by Name

```bash
curl "http://localhost:8080/api/users?name=Alice"
```

### Update User

```bash
curl -X PUT http://localhost:8080/api/users/1 \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Alicia",
    "age": 29
  }'
```

**Response (200 OK):**
```json
{
  "id": 1,
  "username": "alice",
  "firstName": "Alicia",
  "age": 29,
  "updatedAt": "2024-01-15T11:00:00"
}
```

### Delete User

```bash
curl -X DELETE http://localhost:8080/api/users/1
```

**Response (204 No Content)**

### Count Users

```bash
curl http://localhost:8080/api/users/count
```

**Response (200 OK):**
```json
3
```

## 🧪 Testing

The project includes **25 comprehensive tests**:

### UserResourceTest (18 tests)
- ✅ Create user successfully
- ✅ Create user validation failure
- ✅ Create duplicate user (409 Conflict)
- ✅ Get user by ID
- ✅ Get user by ID not found (404)
- ✅ Get user by username
- ✅ Get user by username not found
- ✅ Get all users
- ✅ Get all users paginated
- ✅ Get users by role
- ✅ Get users by status
- ✅ Search users by name
- ✅ Update user
- ✅ Update user not found
- ✅ Update user validation failure
- ✅ Count users
- ✅ Delete user
- ✅ Delete user not found

### ValidationTest (5 tests)
- ✅ Username validation
- ✅ Email validation
- ✅ Age validation
- ✅ Role validation
- ✅ Blank fields validation

### OpenAPITest (2 tests)
- ✅ OpenAPI endpoint
- ✅ Swagger UI

**Run tests:**
```bash
mvnw.cmd test
```

## 🏗️ Architecture Patterns

### Repository Pattern
```
UserResource → UserService → UserRepository
```

- **Resource**: HTTP endpoints, request/response handling
- **Service**: Business logic, validation, transactions
- **Repository**: Data access, CRUD operations

### Exception Handling Flow
```
Exception → GlobalExceptionHandler → ErrorResponse → HTTP Response
```

### Validation Flow
```
Request → @Valid → Bean Validator → ConstraintViolationException → 422 Response
```

## 🔍 Key Features Demonstrated

1. **Complete CRUD Operations**
   - Create (POST)
   - Read (GET by ID, username, list)
   - Update (PUT)
   - Delete (DELETE)

2. **Advanced Querying**
   - Pagination (`?page=0&size=10`)
   - Filtering (`?role=ADMIN`)
   - Searching (`?name=Alice`)

3. **Validation**
   - Bean Validation with `@Valid`
   - Custom validation messages
   - Field-level constraints

4. **Exception Handling**
   - Custom exceptions
   - Global exception mapper
   - Consistent error format

5. **Documentation**
   - OpenAPI 3.0 annotations
   - Swagger UI
   - Interactive API docs

6. **Best Practices**
   - DTOs for API contracts
   - Constructor injection
   - Proper HTTP status codes
   - RESTful resource naming

## 📖 Learning Path

1. **Start with UserResource.java** - See REST endpoint patterns
2. **Explore UserService.java** - Understand business logic layer
3. **Study UserRepository.java** - Learn data access patterns
4. **Review validation** - Check UserCreateRequest.java
5. **Examine exception handling** - GlobalExceptionHandler.java
6. **Run tests** - See comprehensive API testing
7. **Try Swagger UI** - Interactive API exploration

## 🎓 Quiz

1. What HTTP status code should be returned when creating a resource?
2. What's the difference between `@NotNull` and `@NotBlank`?
3. Why use DTOs instead of entities directly in REST APIs?
4. What's the purpose of the `@Provider` annotation?
5. How does pagination improve API performance?

## 🚀 Next Steps

- **Module 05**: Add database persistence with Panache
- **Module 06**: Use DevServices for zero-config testing
- **Module 07**: Make endpoints reactive with Mutiny
- **Module 08**: Add event streaming with Kafka

## 📚 References

- [Quarkus REST Guide](https://quarkus.io/guides/rest)
- [Bean Validation Guide](https://quarkus.io/guides/validation)
- [OpenAPI Guide](https://quarkus.io/guides/openapi-swaggerui)
- [RESTful API Design Best Practices](https://restfulapi.net/)

---

**Module Status**: ✅ Complete - 25 tests passing

**Key Takeaway**: Professional REST APIs require proper validation, exception handling, documentation, and consistent patterns for maintainability and developer experience.
