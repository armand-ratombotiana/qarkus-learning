# 💉 Module 03: Dependency Injection with CDI

> **Master Contexts and Dependency Injection (CDI) in Quarkus**

## 📋 Module Overview

**Duration:** 2 hours
**Difficulty:** 🟢 Beginner
**Prerequisites:** Modules 01-02 completed

### What You'll Learn
- ✅ CDI fundamentals and Arc (Quarkus CDI implementation)
- ✅ Bean scopes and lifecycle
- ✅ Dependency injection patterns
- ✅ Qualifiers and producers
- ✅ Interceptors and decorators
- ✅ Events and observers

---

## 🎓 Theory

### What is CDI?

**Contexts and Dependency Injection (CDI)** is a Java EE/Jakarta EE standard for dependency injection and contextual lifecycle management. Quarkus uses **Arc**, a CDI implementation optimized for build-time processing.

### Why CDI?

```
Without CDI:                    With CDI:
─────────────                   ──────────

UserService service =           @Inject
    new UserService(            UserService service;
        new UserRepository(
            new DatabaseConnection()
        )
    );

// Manual lifecycle              // Automatic lifecycle
// Tight coupling                // Loose coupling
// Hard to test                  // Easy to test
```

---

## 🔍 Bean Scopes

### Available Scopes

```java
// Application Scoped - Single instance for entire application
@ApplicationScoped
public class ConfigService {
    // Shared state across all requests
}

// Singleton - Eagerly created at startup
@Singleton
public class CacheService {
    @PostConstruct
    void init() {
        // Initialize cache at startup
    }
}

// Request Scoped - New instance per HTTP request
@RequestScoped
public class RequestContext {
    private String requestId;
    // Isolated per request
}

// Dependent - New instance for each injection point
@Dependent
public class Helper {
    // No shared state
}
```

### Scope Comparison

| Scope | Lifecycle | Use Case |
|-------|-----------|----------|
| `@ApplicationScoped` | Single instance, lazy | Services, repositories |
| `@Singleton` | Single instance, eager | Caches, startup tasks |
| `@RequestScoped` | Per HTTP request | Request-specific data |
| `@Dependent` | Per injection point | Stateless helpers |

---

## 💻 Hands-On Examples

### 1. Basic Injection

```java
// Service
@ApplicationScoped
public class UserService {

    private static final Logger LOG = Logger.getLogger(UserService.class);

    public User findById(Long id) {
        LOG.infof("Finding user with id: %d", id);
        // Business logic
        return new User(id, "Alice");
    }
}

// Resource
@Path("/users")
public class UserResource {

    @Inject
    UserService userService;  // Field injection

    @GET
    @Path("/{id}")
    public User getUser(@PathParam("id") Long id) {
        return userService.findById(id);
    }
}
```

### 2. Constructor Injection (Recommended)

```java
@Path("/products")
public class ProductResource {

    private final ProductService productService;
    private final PricingService pricingService;

    @Inject
    public ProductResource(
        ProductService productService,
        PricingService pricingService
    ) {
        this.productService = productService;
        this.pricingService = pricingService;
    }

    @GET
    @Path("/{id}")
    public Product getProduct(@PathParam("id") Long id) {
        Product product = productService.findById(id);
        product.setPrice(pricingService.calculatePrice(product));
        return product;
    }
}
```

### 3. Qualifiers

```java
// Define qualifier
@Qualifier
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER})
public @interface Premium {}

// Multiple implementations
@ApplicationScoped
public class StandardPricingService implements PricingService {
    public BigDecimal calculate(Product product) {
        return product.getBasePrice();
    }
}

@Premium
@ApplicationScoped
public class PremiumPricingService implements PricingService {
    public BigDecimal calculate(Product product) {
        return product.getBasePrice().multiply(new BigDecimal("0.9"));
    }
}

// Use qualifier
@Path("/products")
public class ProductResource {

    @Inject
    @Premium
    PricingService pricingService;
}
```

### 4. Producers

```java
@ApplicationScoped
public class DatabaseProducer {

    @Produces
    @ApplicationScoped
    public DataSource createDataSource() {
        // Complex initialization logic
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://localhost:5432/mydb");
        config.setUsername("user");
        config.setPassword("password");
        config.setMaximumPoolSize(10);

        return new HikariDataSource(config);
    }

    @Produces
    @RequestScoped
    public RequestContext createRequestContext() {
        RequestContext ctx = new RequestContext();
        ctx.setRequestId(UUID.randomUUID().toString());
        ctx.setTimestamp(Instant.now());
        return ctx;
    }
}
```

### 5. Bean Lifecycle

```java
@ApplicationScoped
public class LifecycleDemo {

    private static final Logger LOG = Logger.getLogger(LifecycleDemo.class);

    // Constructor called first
    public LifecycleDemo() {
        LOG.info("1. Constructor called");
    }

    // Dependency injection happens here
    @Inject
    SomeService service;

    // Called after injection complete
    @PostConstruct
    void init() {
        LOG.info("2. PostConstruct called - dependencies ready");
        // Initialization logic here
    }

    // Called before bean is destroyed
    @PreDestroy
    void cleanup() {
        LOG.info("3. PreDestroy called - cleanup resources");
        // Cleanup logic here
    }
}
```

### 6. Events and Observers

```java
// Event class
public class UserCreatedEvent {
    private final User user;

    public UserCreatedEvent(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }
}

// Event producer
@ApplicationScoped
public class UserService {

    @Inject
    Event<UserCreatedEvent> userCreatedEvent;

    public User create(User user) {
        // Save user
        user.persist();

        // Fire event
        userCreatedEvent.fire(new UserCreatedEvent(user));

        return user;
    }
}

// Event observer
@ApplicationScoped
public class EmailService {

    void onUserCreated(@Observes UserCreatedEvent event) {
        User user = event.getUser();
        // Send welcome email
        sendWelcomeEmail(user);
    }
}

@ApplicationScoped
public class AuditService {

    void onUserCreated(@Observes UserCreatedEvent event) {
        // Log audit entry
        logUserCreation(event.getUser());
    }
}
```

---

## 🧪 Practical Lab

### Exercise: Build a Multi-Layer Application

Create a complete application with proper dependency injection:

1. **Repository Layer**
```java
@ApplicationScoped
public class UserRepository {
    // Data access logic
}
```

2. **Service Layer**
```java
@ApplicationScoped
public class UserService {
    @Inject UserRepository repository;
    @Inject Event<UserEvent> events;
}
```

3. **Resource Layer**
```java
@Path("/users")
public class UserResource {
    @Inject UserService service;
}
```

---

## 🎯 Key Takeaways

✅ **CDI provides loose coupling** through dependency injection
✅ **Choose appropriate scopes** for different use cases
✅ **Constructor injection** is preferred for testability
✅ **Qualifiers** disambiguate multiple implementations
✅ **Events** enable loose coupling between components
✅ **Lifecycle callbacks** manage initialization and cleanup

---

## 🔗 Additional Resources

- [Quarkus CDI Reference](https://quarkus.io/guides/cdi-reference)
- [Arc - Quarkus CDI Implementation](https://quarkus.io/guides/cdi)
- [Jakarta CDI Specification](https://jakarta.ee/specifications/cdi/)

---

<div align="center">

[⬅️ Previous Module](../02-Quarkus-Core) | [Back to Main](../README.md) | [Next Module ➡️](../04-REST-Services)

</div>
