# 🌟 Quarkus Best Practices

A comprehensive guide to building production-ready Quarkus applications.

---

## 🏗️ Project Structure

### Recommended Package Layout

```
com.example.myapp/
├── config/              # Configuration classes
├── domain/              # Domain models / entities
├── repository/          # Data access layer
├── service/             # Business logic
├── resource/            # REST endpoints (JAX-RS resources)
├── dto/                 # Data Transfer Objects
├── mapper/              # Entity-DTO mappers
├── exception/           # Custom exceptions and handlers
├── util/                # Utility classes
└── security/            # Security configuration
```

### Multi-Module Projects

```
my-quarkus-app/
├── my-app-domain/       # Entities, DTOs
├── my-app-service/      # Business logic
├── my-app-rest/         # REST API
└── my-app-common/       # Shared utilities
```

---

## 💉 Dependency Injection

### ✅ Do's

```java
// Use constructor injection (testable)
@Path("/users")
public class UserResource {
    private final UserService service;

    @Inject
    public UserResource(UserService service) {
        this.service = service;
    }
}

// Use appropriate scopes
@ApplicationScoped  // For stateless services
public class UserService { }

@RequestScoped      // For request-specific data
public class RequestContext { }
```

### ❌ Don'ts

```java
// Avoid field injection when possible
@Inject
UserService service;  // Harder to test

// Don't use @Singleton unless necessary
@Singleton  // Eager initialization
public class Service { }  // Use @ApplicationScoped instead
```

---

## 🌐 REST API Design

### Resource Naming

```java
// ✅ Good: Plural nouns, clear hierarchy
@Path("/api/users")
@Path("/api/users/{userId}/orders")

// ❌ Bad: Verbs, inconsistent
@Path("/getUser")
@Path("/user-orders")
```

### HTTP Status Codes

```java
@POST
public Response create(User user) {
    user.persist();
    return Response.status(201)              // 201 Created
        .entity(user)
        .build();
}

@GET
@Path("/{id}")
public Response getById(@PathParam("id") Long id) {
    return User.findByIdOptional(id)
        .map(u -> Response.ok(u).build())    // 200 OK
        .orElse(Response.status(404).build()); // 404 Not Found
}

@PUT
@Path("/{id}")
public Response update(@PathParam("id") Long id, User user) {
    // Business logic
    return Response.noContent().build();      // 204 No Content
}
```

### Exception Handling

```java
// Global exception mapper
@Provider
public class ValidationExceptionMapper
    implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        return Response.status(400)
            .entity(Map.of(
                "errors", exception.getConstraintViolations().stream()
                    .map(cv -> Map.of(
                        "field", cv.getPropertyPath().toString(),
                        "message", cv.getMessage()
                    ))
                    .toList()
            ))
            .build();
    }
}
```

---

## 🗄️ Database & Persistence

### Entity Design

```java
// ✅ Good: Proper validation, auditing
@Entity
public class Product extends PanacheEntity {

    @NotBlank
    @Size(min = 2, max = 100)
    public String name;

    @NotNull
    @Positive
    public BigDecimal price;

    @CreationTimestamp
    public LocalDateTime createdAt;

    @UpdateTimestamp
    public LocalDateTime updatedAt;

    @Version
    public Long version;  // Optimistic locking
}
```

### Transaction Management

```java
// ✅ Transactional at resource level for CRUD
@Path("/products")
@Transactional
public class ProductResource {

    @POST
    public Response create(Product product) {
        product.persist();
        return Response.status(201).entity(product).build();
    }
}

// ✅ Or at service level for business logic
@ApplicationScoped
public class OrderService {

    @Transactional
    public Order createOrder(OrderRequest request) {
        // Multiple database operations
        Order order = new Order();
        order.persist();

        for (OrderItemRequest item : request.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.persist();
        }

        return order;
    }
}
```

### Query Optimization

```java
// ✅ Use pagination for large datasets
public List<Product> findAll(int page, int size) {
    return Product.findAll()
        .page(Page.of(page, size))
        .list();
}

// ✅ Use projections to limit data
public List<ProductSummary> findSummaries() {
    return Product.find("SELECT new ProductSummary(p.id, p.name, p.price) FROM Product p")
        .project(ProductSummary.class)
        .list();
}

// ✅ Eager fetch only when needed
@ManyToOne(fetch = FetchType.LAZY)  // Default
public Category category;
```

---

## ⚙️ Configuration

### Profile-Based Configuration

```properties
# Common
app.name=My App
quarkus.http.port=8080

# Development
%dev.quarkus.log.level=DEBUG
%dev.quarkus.hibernate-orm.database.generation=drop-and-create

# Test
%test.quarkus.datasource.jdbc.url=jdbc:h2:mem:test

# Production
%prod.quarkus.log.level=WARN
%prod.quarkus.hibernate-orm.database.generation=validate
%prod.quarkus.datasource.jdbc.url=${DATABASE_URL}
```

### Type-Safe Configuration

```java
// ✅ Use @ConfigMapping for complex config
@ConfigMapping(prefix = "app")
public interface AppConfig {
    String name();
    String version();
    Features features();

    interface Features {
        boolean cache();
        boolean metrics();
    }
}

// Inject and use
@Inject
AppConfig config;
```

---

## 🔐 Security

### Authentication & Authorization

```java
// ✅ Use role-based access control
@Path("/admin")
@RolesAllowed("admin")
public class AdminResource { }

// ✅ Method-level security
@Path("/users")
public class UserResource {

    @GET
    @PermitAll
    public List<User> getAll() { }

    @POST
    @RolesAllowed({"admin", "manager"})
    public Response create(User user) { }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("admin")
    public Response delete(@PathParam("id") Long id) { }
}
```

### Sensitive Data

```properties
# ❌ Never commit secrets
database.password=mysecret

# ✅ Use environment variables
database.password=${DB_PASSWORD}

# ✅ Or use Vault
quarkus.vault.url=http://localhost:8200
```

---

## 📝 Logging

### Best Practices

```java
// ✅ Use parameterized logging
LOG.infof("User %s performed action %s", username, action);

// ❌ Avoid string concatenation
LOG.info("User " + username + " performed " + action);

// ✅ Use appropriate log levels
LOG.trace("Detailed debugging info");
LOG.debug("Development diagnostics");
LOG.info("Important events");
LOG.warn("Warnings");
LOG.error("Errors", exception);

// ✅ Check log level before expensive operations
if (LOG.isDebugEnabled()) {
    LOG.debug("Expensive: " + expensiveOperation());
}
```

---

## 🧪 Testing

### Test Organization

```java
// Unit test
@QuarkusTest
public class UserServiceTest {

    @Inject
    UserService service;

    @InjectMock
    UserRepository repository;

    @Test
    public void testFindById() {
        // Given
        User mockUser = new User(1L, "Alice");
        Mockito.when(repository.findById(1L))
            .thenReturn(mockUser);

        // When
        User result = service.findById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Alice");
    }
}

// Integration test
@QuarkusTest
@TestTransaction
public class ProductResourceTest {

    @Test
    public void testCreateProduct() {
        Product product = new Product();
        product.name = "Test Product";
        product.price = new BigDecimal("99.99");

        given()
            .contentType(ContentType.JSON)
            .body(product)
            .when()
            .post("/api/products")
            .then()
            .statusCode(201)
            .body("name", equalTo("Test Product"));
    }
}
```

---

## 🚀 Performance

### Native Image

```properties
# Enable native image build
quarkus.native.enabled=true

# Optimize for size
quarkus.native.container-build=true
quarkus.native.builder-image=quay.io/quarkus/ubi-quarkus-mandrel-builder-image:jdk-21

# Configure memory
quarkus.native.native-image-xmx=8g
```

### Caching

```java
// ✅ Use Caffeine cache
@ApplicationScoped
public class ProductService {

    @CacheResult(cacheName = "products")
    public Product findById(Long id) {
        return Product.findById(id);
    }

    @CacheInvalidate(cacheName = "products")
    public void update(Product product) {
        product.persist();
    }
}
```

---

## 📦 Deployment

### Docker

```dockerfile
# Multi-stage build
FROM maven:3.8-openjdk-17 AS build
COPY . /app
WORKDIR /app
RUN mvn package -DskipTests

FROM registry.access.redhat.com/ubi8/openjdk-17-runtime:latest
COPY --from=build /app/target/quarkus-app /app
EXPOSE 8080
CMD ["java", "-jar", "/app/quarkus-run.jar"]
```

### Kubernetes

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: my-quarkus-app
spec:
  replicas: 3
  selector:
    matchLabels:
      app: my-quarkus-app
  template:
    metadata:
      labels:
        app: my-quarkus-app
    spec:
      containers:
      - name: app
        image: my-quarkus-app:1.0
        ports:
        - containerPort: 8080
        resources:
          requests:
            memory: "256Mi"
            cpu: "250m"
          limits:
            memory: "512Mi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /q/health/live
            port: 8080
        readinessProbe:
          httpGet:
            path: /q/health/ready
            port: 8080
```

---

## 🔍 Monitoring

### Health Checks

```java
@Liveness
@ApplicationScoped
public class LivenessCheck implements HealthCheck {

    @Override
    public HealthCheckResponse call() {
        return HealthCheckResponse.up("Application is alive");
    }
}

@Readiness
@ApplicationScoped
public class ReadinessCheck implements HealthCheck {

    @Inject
    DataSource dataSource;

    @Override
    public HealthCheckResponse call() {
        try (Connection conn = dataSource.getConnection()) {
            return HealthCheckResponse.up("Database connection OK");
        } catch (SQLException e) {
            return HealthCheckResponse.down("Database connection failed");
        }
    }
}
```

---

## 📚 Documentation

### OpenAPI

```java
@Path("/users")
@Tag(name = "User Management", description = "APIs for managing users")
public class UserResource {

    @GET
    @Path("/{id}")
    @Operation(summary = "Get user by ID", description = "Returns a single user")
    @APIResponse(responseCode = "200", description = "User found")
    @APIResponse(responseCode = "404", description = "User not found")
    public Response getUser(@PathParam("id") Long id) {
        // Implementation
    }
}
```

---

<div align="center">

**Follow these best practices to build robust Quarkus applications!**

[⬅️ Back to Docs](../README.md)

</div>
