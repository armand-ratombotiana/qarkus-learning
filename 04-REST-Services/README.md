# 🌐 Module 04: REST Services with JAX-RS

> **Build production-ready RESTful APIs with Quarkus**

## 📋 Module Overview

**Duration:** 4 hours
**Difficulty:** 🟡 Intermediate
**Prerequisites:** Modules 01-03 completed

### What You'll Learn
- ✅ Advanced JAX-RS concepts and annotations
- ✅ Request/Response handling
- ✅ JSON serialization with JSON-B
- ✅ Input validation with Bean Validation
- ✅ Exception handling and error responses
- ✅ Content negotiation
- ✅ CORS configuration
- ✅ OpenAPI and Swagger documentation

---

## 🎓 Theory

### JAX-RS Architecture

```
┌──────────────────────────────────────────────────┐
│              HTTP REQUEST                        │
│  POST /api/users {"name": "Alice", "age": 30}   │
└────────────────┬─────────────────────────────────┘
                 │
                 ↓
┌────────────────────────────────────────────────────┐
│           JAX-RS CONTAINER (RESTEasy)              │
│  1. Parse request                                  │
│  2. Route to resource method                       │
│  3. Deserialize JSON to Java                       │
│  4. Validate input                                 │
│  5. Invoke method                                  │
└────────────────┬───────────────────────────────────┘
                 │
                 ↓
┌────────────────────────────────────────────────────┐
│           RESOURCE CLASS                           │
│  @Path("/api/users")                               │
│  public class UserResource {                       │
│      @POST                                         │
│      public Response create(User user) {...}       │
│  }                                                 │
└────────────────┬───────────────────────────────────┘
                 │
                 ↓
┌────────────────────────────────────────────────────┐
│              HTTP RESPONSE                         │
│  201 Created                                       │
│  {"id": 1, "name": "Alice", "age": 30}            │
└────────────────────────────────────────────────────┘
```

### Key JAX-RS Annotations

| Annotation | Purpose | Example |
|------------|---------|---------|
| `@Path` | Maps URL path | `@Path("/users")` |
| `@GET` | HTTP GET method | `@GET` |
| `@POST` | HTTP POST method | `@POST` |
| `@PUT` | HTTP PUT method | `@PUT` |
| `@DELETE` | HTTP DELETE method | `@DELETE` |
| `@PathParam` | Extract path parameter | `@PathParam("id")` |
| `@QueryParam` | Extract query parameter | `@QueryParam("page")` |
| `@HeaderParam` | Extract header value | `@HeaderParam("Authorization")` |
| `@Produces` | Response content type | `@Produces(MediaType.APPLICATION_JSON)` |
| `@Consumes` | Request content type | `@Consumes(MediaType.APPLICATION_JSON)` |

### HTTP Status Codes

```
┌──────────────┬─────────────────────────────────────────┐
│ Code Range   │ Meaning                                 │
├──────────────┼─────────────────────────────────────────┤
│ 2xx Success  │                                         │
│  200 OK      │ Request successful                      │
│  201 Created │ Resource created                        │
│  204 No Content │ Successful, no body                  │
├──────────────┼─────────────────────────────────────────┤
│ 4xx Client Error │                                     │
│  400 Bad Request │ Invalid request                     │
│  401 Unauthorized │ Authentication required            │
│  403 Forbidden │ Access denied                         │
│  404 Not Found │ Resource doesn't exist                │
│  422 Unprocessable Entity │ Validation failed          │
├──────────────┼─────────────────────────────────────────┤
│ 5xx Server Error │                                     │
│  500 Internal Server Error │ Server fault             │
│  503 Service Unavailable │ Temporary unavailable      │
└──────────────┴─────────────────────────────────────────┘
```

---

## 💻 Hands-On: Building a Complete REST API

### Project Setup

```bash
quarkus create app com.learning:rest-api-demo \
  --extension='rest,rest-jackson,hibernate-validator,smallrye-openapi' \
  --no-code

cd rest-api-demo
```

### 1. Domain Model

**Create `User.java`:**

```java
package com.learning.model;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;

public class User {

    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotNull(message = "Age is required")
    @Min(value = 18, message = "Age must be at least 18")
    @Max(value = 120, message = "Age must be less than 120")
    private Integer age;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public User() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public User(Long id, String name, String email, Integer age) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.age = age;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) {
        this.name = name;
        this.updatedAt = LocalDateTime.now();
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        this.email = email;
        this.updatedAt = LocalDateTime.now();
    }

    public Integer getAge() { return age; }
    public void setAge(Integer age) {
        this.age = age;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // equals, hashCode, toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", name='" + name + "', email='" + email + "', age=" + age + "}";
    }
}
```

### 2. Service Layer

**Create `UserService.java`:**

```java
package com.learning.service;

import com.learning.model.User;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.NotFoundException;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@ApplicationScoped
public class UserService {

    private final Map<Long, User> users = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public UserService() {
        // Initialize with sample data
        create(new User(null, "Alice Johnson", "alice@example.com", 28));
        create(new User(null, "Bob Smith", "bob@example.com", 35));
        create(new User(null, "Charlie Brown", "charlie@example.com", 42));
    }

    public List<User> findAll() {
        return new ArrayList<>(users.values());
    }

    public List<User> findByName(String name) {
        return users.values().stream()
            .filter(user -> user.getName().toLowerCase().contains(name.toLowerCase()))
            .collect(Collectors.toList());
    }

    public Optional<User> findById(Long id) {
        return Optional.ofNullable(users.get(id));
    }

    public User create(User user) {
        Long id = idGenerator.getAndIncrement();
        user.setId(id);
        users.put(id, user);
        return user;
    }

    public User update(Long id, User updatedUser) {
        User existing = users.get(id);
        if (existing == null) {
            throw new NotFoundException("User not found with id: " + id);
        }

        existing.setName(updatedUser.getName());
        existing.setEmail(updatedUser.getEmail());
        existing.setAge(updatedUser.getAge());

        return existing;
    }

    public void delete(Long id) {
        User removed = users.remove(id);
        if (removed == null) {
            throw new NotFoundException("User not found with id: " + id);
        }
    }

    public long count() {
        return users.size();
    }

    public boolean exists(Long id) {
        return users.containsKey(id);
    }
}
```

### 3. REST Resource

**Create `UserResource.java`:**

```java
package com.learning.resource;

import com.learning.model.User;
import com.learning.service.UserService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.logging.Logger;

import java.net.URI;
import java.util.List;

@Path("/api/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "User Management", description = "APIs for managing users")
public class UserResource {

    private static final Logger LOG = Logger.getLogger(UserResource.class);

    @Inject
    UserService userService;

    @Context
    UriInfo uriInfo;

    @GET
    @Operation(summary = "Get all users", description = "Returns a list of all users")
    @APIResponse(responseCode = "200", description = "Success",
        content = @Content(schema = @Schema(implementation = User.class)))
    public Response getAllUsers(
        @QueryParam("name") String name,
        @QueryParam("page") @DefaultValue("0") int page,
        @QueryParam("size") @DefaultValue("10") int size
    ) {
        LOG.infof("Getting all users (page=%d, size=%d, name=%s)", page, size, name);

        List<User> users = name != null && !name.isEmpty()
            ? userService.findByName(name)
            : userService.findAll();

        // Simple pagination
        int start = page * size;
        int end = Math.min(start + size, users.size());
        List<User> paginatedUsers = users.subList(start, end);

        return Response.ok(paginatedUsers)
            .header("X-Total-Count", users.size())
            .build();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Get user by ID")
    @APIResponse(responseCode = "200", description = "User found")
    @APIResponse(responseCode = "404", description = "User not found")
    public Response getUserById(@PathParam("id") Long id) {
        LOG.infof("Getting user by id: %d", id);

        return userService.findById(id)
            .map(user -> Response.ok(user).build())
            .orElse(Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse("User not found with id: " + id))
                .build());
    }

    @POST
    @Operation(summary = "Create new user")
    @APIResponse(responseCode = "201", description = "User created")
    @APIResponse(responseCode = "400", description = "Invalid input")
    public Response createUser(@Valid User user) {
        LOG.infof("Creating user: %s", user);

        User created = userService.create(user);

        URI location = uriInfo.getAbsolutePathBuilder()
            .path(created.getId().toString())
            .build();

        return Response.created(location)
            .entity(created)
            .build();
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Update existing user")
    @APIResponse(responseCode = "200", description = "User updated")
    @APIResponse(responseCode = "404", description = "User not found")
    public Response updateUser(@PathParam("id") Long id, @Valid User user) {
        LOG.infof("Updating user with id: %d", id);

        try {
            User updated = userService.update(id, user);
            return Response.ok(updated).build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse(e.getMessage()))
                .build();
        }
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete user")
    @APIResponse(responseCode = "204", description = "User deleted")
    @APIResponse(responseCode = "404", description = "User not found")
    public Response deleteUser(@PathParam("id") Long id) {
        LOG.infof("Deleting user with id: %d", id);

        try {
            userService.delete(id);
            return Response.noContent().build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse(e.getMessage()))
                .build();
        }
    }

    @GET
    @Path("/count")
    @Produces(MediaType.TEXT_PLAIN)
    @Operation(summary = "Count users")
    public long countUsers() {
        return userService.count();
    }

    // Error response model
    public static class ErrorResponse {
        private String message;
        private long timestamp;

        public ErrorResponse(String message) {
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }

        public String getMessage() { return message; }
        public long getTimestamp() { return timestamp; }
    }
}
```

### 4. Exception Handling

**Create `GlobalExceptionHandler.java`:**

```java
package com.learning.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Provider
public class GlobalExceptionHandler implements ExceptionMapper<Exception> {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionHandler.class);

    @Override
    public Response toResponse(Exception exception) {
        LOG.error("Exception caught:", exception);

        if (exception instanceof ConstraintViolationException) {
            return handleValidationException((ConstraintViolationException) exception);
        }

        if (exception instanceof NotFoundException) {
            return handleNotFoundException((NotFoundException) exception);
        }

        // Generic error response
        Map<String, Object> error = new HashMap<>();
        error.put("error", "Internal Server Error");
        error.put("message", exception.getMessage());
        error.put("timestamp", System.currentTimeMillis());

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .entity(error)
            .build();
    }

    private Response handleValidationException(ConstraintViolationException exception) {
        Set<ConstraintViolation<?>> violations = exception.getConstraintViolations();

        Map<String, Object> error = new HashMap<>();
        error.put("error", "Validation Failed");
        error.put("violations", violations.stream()
            .map(v -> Map.of(
                "field", v.getPropertyPath().toString(),
                "message", v.getMessage()
            ))
            .toList());
        error.put("timestamp", System.currentTimeMillis());

        return Response.status(Response.Status.BAD_REQUEST)
            .entity(error)
            .build();
    }

    private Response handleNotFoundException(NotFoundException exception) {
        Map<String, Object> error = new HashMap<>();
        error.put("error", "Not Found");
        error.put("message", exception.getMessage());
        error.put("timestamp", System.currentTimeMillis());

        return Response.status(Response.Status.NOT_FOUND)
            .entity(error)
            .build();
    }
}
```

### 5. CORS Configuration

**Add to `application.properties`:**

```properties
# CORS Configuration
quarkus.http.cors=true
quarkus.http.cors.origins=http://localhost:3000,http://localhost:4200
quarkus.http.cors.methods=GET,POST,PUT,DELETE,OPTIONS
quarkus.http.cors.headers=accept,authorization,content-type,x-requested-with
quarkus.http.cors.exposed-headers=Content-Disposition
quarkus.http.cors.access-control-max-age=24H

# OpenAPI
quarkus.smallrye-openapi.path=/openapi
quarkus.swagger-ui.always-include=true
quarkus.swagger-ui.path=/swagger-ui
```

---

## 🧪 Testing the API

### 1. Get All Users

```bash
curl -X GET http://localhost:8080/api/users
```

### 2. Get User by ID

```bash
curl -X GET http://localhost:8080/api/users/1
```

### 3. Create User

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Diana Prince",
    "email": "diana@example.com",
    "age": 30
  }'
```

### 4. Update User

```bash
curl -X PUT http://localhost:8080/api/users/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice Williams",
    "email": "alice.williams@example.com",
    "age": 29
  }'
```

### 5. Delete User

```bash
curl -X DELETE http://localhost:8080/api/users/1
```

### 6. Search by Name

```bash
curl -X GET "http://localhost:8080/api/users?name=Alice"
```

### 7. Pagination

```bash
curl -X GET "http://localhost:8080/api/users?page=0&size=2"
```

---

## 📊 Swagger UI

Visit: `http://localhost:8080/swagger-ui`

The Swagger UI provides an interactive API documentation where you can:
- View all endpoints
- See request/response schemas
- Test APIs directly from the browser
- Download OpenAPI specification

---

## 🎯 Key Takeaways

✅ **JAX-RS** provides standard REST API development
✅ **Bean Validation** ensures data integrity
✅ **Exception handling** creates consistent error responses
✅ **OpenAPI** generates automatic documentation
✅ **CORS** enables frontend integration
✅ **Response.Status** provides semantic HTTP responses

---

<div align="center">

[⬅️ Previous Module](../03-Dependency-Injection) | [Back to Main](../README.md) | [Next Module ➡️](../05-Persistence-with-Hibernate-ORM-Panache)

</div>
