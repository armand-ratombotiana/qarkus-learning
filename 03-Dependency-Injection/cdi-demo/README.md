# CDI Demo - Module 03 Implementation

Complete working project demonstrating Contexts and Dependency Injection (CDI) in Quarkus.

## 🎯 What This Project Demonstrates

- ✅ Constructor injection (recommended)
- ✅ Field injection
- ✅ Bean scopes (@ApplicationScoped, @RequestScoped)
- ✅ Qualifiers for disambiguation
- ✅ CDI events and observers
- ✅ Service layer architecture
- ✅ Repository pattern

## 📁 Project Structure

```
cdi-demo/
├── src/
│   ├── main/
│   │   ├── java/com/learning/
│   │   │   ├── User.java                       # Model
│   │   │   ├── repository/
│   │   │   │   └── UserRepository.java         # @ApplicationScoped
│   │   │   ├── service/
│   │   │   │   ├── UserService.java            # Constructor injection
│   │   │   │   ├── GreetingService.java        # Interface
│   │   │   │   ├── StandardGreetingService.java
│   │   │   │   └── PremiumGreetingService.java # With @Premium
│   │   │   ├── qualifier/
│   │   │   │   └── Premium.java                # Custom qualifier
│   │   │   ├── event/
│   │   │   │   ├── UserCreatedEvent.java       # CDI event
│   │   │   │   ├── EmailService.java           # Event observer
│   │   │   │   └── AuditService.java           # Event observer
│   │   │   ├── producer/
│   │   │   │   └── RequestScopedBean.java      # @RequestScoped
│   │   │   └── resource/
│   │   │       ├── UserResource.java
│   │   │       ├── GreetingResource.java
│   │   │       └── ScopeResource.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/learning/
│           ├── UserResourceTest.java            # 7 tests
│           ├── GreetingResourceTest.java        # 2 tests
│           ├── ScopeResourceTest.java           # 1 test
│           └── EventTest.java                   # 1 test
└── pom.xml
```

## 🚀 Running the Application

```bash
cd 03-Dependency-Injection/cdi-demo

# Run in development mode
./mvnw quarkus:dev

# Windows
mvnw.cmd quarkus:dev
```

## 🧪 Testing Endpoints

### User Management

```bash
# Get all users
curl http://localhost:8080/api/users

# Get user by ID
curl http://localhost:8080/api/users/1

# Get user by username
curl http://localhost:8080/api/users/username/alice

# Create new user
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"username":"charlie","email":"charlie@example.com","role":"USER"}'

# Count users
curl http://localhost:8080/api/users/count

# Delete user
curl -X DELETE http://localhost:8080/api/users/2
```

### Greetings (Qualifiers Demo)

```bash
# Standard greeting
curl http://localhost:8080/api/greetings/standard/Alice
# Output: Hello, Alice

# Premium greeting (with @Premium qualifier)
curl http://localhost:8080/api/greetings/premium/Bob
# Output: Welcome, esteemed Bob! We're honored to serve you.
```

### Scopes Demo

```bash
# Request-scoped bean (new instance per request)
curl http://localhost:8080/api/scope/request

# Call again - different requestId
curl http://localhost:8080/api/scope/request
```

## 🧪 Running Tests

```bash
# Run all tests
./mvnw test
```

**Expected output:**
```
Tests run: 11, Failures: 0, Errors: 0, Skipped: 0 ✅

UserResourceTest: 7 tests
GreetingResourceTest: 2 tests
ScopeResourceTest: 1 test
EventTest: 1 test
```

## 🎓 Learning Points

### 1. Constructor Injection (Recommended)

```java
@ApplicationScoped
public class UserService {

    private final UserRepository repository;

    @Inject
    public UserService(UserRepository repository) {
        this.repository = repository;
    }
}
```

**Benefits:**
- Immutable dependencies (final fields)
- Easy to test (no reflection needed)
- Clear dependencies
- Compile-time safety

### 2. Bean Scopes

```java
// Application Scoped - Single instance
@ApplicationScoped
public class UserRepository { }

// Request Scoped - New instance per HTTP request
@RequestScoped
public class RequestScopedBean { }

// Singleton - Eagerly created at startup
@Singleton
public class StartupBean { }

// Dependent - New instance per injection point
@Dependent
public class HelperBean { }
```

### 3. Qualifiers

```java
// Define qualifier
@Qualifier
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.FIELD})
public @interface Premium { }

// Apply to implementation
@Premium
@ApplicationScoped
public class PremiumGreetingService implements GreetingService { }

// Inject with qualifier
@Inject
@Premium
GreetingService premiumService;
```

### 4. CDI Events

```java
// Event class
public class UserCreatedEvent {
    private final User user;
    // Constructor, getter
}

// Fire event
@Inject
Event<UserCreatedEvent> event;

public void createUser(User user) {
    // Save user
    event.fire(new UserCreatedEvent(user));
}

// Observe event
public void onUserCreated(@Observes UserCreatedEvent event) {
    // Handle event
}
```

### 5. Lifecycle Callbacks

```java
@ApplicationScoped
public class MyService {

    @PostConstruct
    void init() {
        // Called after injection
    }

    @PreDestroy
    void cleanup() {
        // Called before bean destruction
    }
}
```

## 💡 Key Concepts Demonstrated

### Dependency Injection Benefits

1. **Loose Coupling** - Services depend on interfaces, not implementations
2. **Testability** - Easy to mock dependencies
3. **Maintainability** - Clear dependency graph
4. **Flexibility** - Easy to swap implementations

### CDI vs Manual Wiring

**Without CDI:**
```java
public class UserResource {
    private UserService service = new UserService(
        new UserRepository()
    );
}
```

**With CDI:**
```java
@Inject
UserService service;  // Automatically injected!
```

### Event-Driven Decoupling

```
UserService.createUser()
    ↓
Fires UserCreatedEvent
    ↓
    ├─→ EmailService.onUserCreated()  (sends email)
    └─→ AuditService.onUserCreated()  (logs audit)

All observers notified automatically!
```

## 🔧 Configuration

```properties
# Arc (CDI) Configuration
quarkus.arc.remove-unused-beans=false
quarkus.arc.dev-mode.monitoring-enabled=true
```

## 💡 Exercises

1. **Add a new service** with constructor injection
2. **Create a custom qualifier** for different payment methods
3. **Implement a new event** (e.g., UserDeletedEvent)
4. **Add a @Singleton bean** that initializes at startup
5. **Create a producer method** for complex object creation

## 🐛 Troubleshooting

### Unsatisfied Dependency

```
Error: Unsatisfied dependency for type 'UserService'
```

**Solution:** Ensure the bean has a proper scope annotation:
```java
@ApplicationScoped  // Add this!
public class UserService { }
```

### Ambiguous Dependencies

```
Error: Ambiguous dependencies for type 'GreetingService'
```

**Solution:** Use qualifiers to disambiguate:
```java
@Inject
@Premium  // Qualifier specifies which implementation
GreetingService service;
```

### Circular Dependencies

```
Error: Circular dependency detected
```

**Solution:** Redesign your architecture or use `@Inject Instance<T>`:
```java
@Inject
Instance<ServiceB> serviceB;
```

## ✅ Success Criteria

- ✅ Application starts without errors
- ✅ All 11 tests pass
- ✅ Constructor injection works
- ✅ Qualifiers disambiguate implementations
- ✅ Events fire and observers receive them
- ✅ Request-scoped beans create new instances per request
- ✅ Can create, read, and delete users

## ➡️ Next Steps

Continue to [Module 04: REST Services](../../04-REST-Services) for complete CRUD API with validation.

---

**Congratulations! You've mastered CDI in Quarkus!** 🎉
