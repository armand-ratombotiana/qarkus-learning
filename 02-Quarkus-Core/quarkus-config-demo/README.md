# Quarkus Configuration Demo - Module 02 Implementation

Complete working project demonstrating Quarkus configuration, logging, and lifecycle management.

## 🎯 What This Project Demonstrates

- ✅ Type-safe configuration with `@ConfigMapping`
- ✅ Profile-based configuration (dev/test/prod)
- ✅ Property injection with `@ConfigProperty`
- ✅ Structured logging with JBoss Logging
- ✅ Application lifecycle events
- ✅ Health checks (liveness/readiness)
- ✅ Configuration validation

## 📁 Project Structure

```
quarkus-config-demo/
├── src/
│   ├── main/
│   │   ├── java/com/learning/
│   │   │   ├── config/
│   │   │   │   └── AppConfig.java           # Type-safe configuration
│   │   │   ├── resource/
│   │   │   │   ├── ConfigResource.java      # Config REST endpoints
│   │   │   │   └── LoggingResource.java     # Logging demonstrations
│   │   │   ├── service/
│   │   │   │   └── ConfigService.java       # Config business logic
│   │   │   └── lifecycle/
│   │   │       ├── ApplicationLifecycle.java # Startup/Shutdown hooks
│   │   │       └── CustomHealthCheck.java    # Health check implementations
│   │   └── resources/
│   │       └── application.properties        # All configuration
│   └── test/
│       └── java/com/learning/
│           ├── ConfigResourceTest.java       # 5 tests
│           ├── LoggingResourceTest.java      # 5 tests
│           ├── HealthCheckTest.java          # 3 tests
│           └── ConfigServiceTest.java        # 3 tests
└── pom.xml
```

## 🚀 Running the Application

```bash
cd 02-Quarkus-Core/quarkus-config-demo

# Run in development mode
./mvnw quarkus:dev

# Windows
mvnw.cmd quarkus:dev
```

## 🧪 Testing Endpoints

### Configuration Endpoints

```bash
# Get all configuration
curl http://localhost:8080/api/config/all

# Get feature flags
curl http://localhost:8080/api/config/features

# Get database config
curl http://localhost:8080/api/config/database

# Get email config
curl http://localhost:8080/api/config/email

# Get environment info
curl http://localhost:8080/api/config/environment
```

### Logging Endpoints

```bash
# Demonstrate logging levels
curl http://localhost:8080/api/logging/demo

# Parameterized logging
curl "http://localhost:8080/api/logging/parameterized?user=Alice&action=login"

# Error logging (no error)
curl "http://localhost:8080/api/logging/error?throw=false"

# Error logging (with error)
curl "http://localhost:8080/api/logging/error?throw=true"

# Conditional logging
curl http://localhost:8080/api/logging/conditional
```

### Health Check Endpoints

```bash
# Liveness probe
curl http://localhost:8080/q/health/live

# Readiness probe
curl http://localhost:8080/q/health/ready

# All health checks
curl http://localhost:8080/q/health
```

## 🧪 Running Tests

```bash
# Run all tests
./mvnw test
```

**Expected output:**
```
Tests run: 16, Failures: 0, Errors: 0, Skipped: 0 ✅

ConfigResourceTest: 5 tests
LoggingResourceTest: 5 tests
HealthCheckTest: 3 tests
ConfigServiceTest: 3 tests
```

## 🎓 Learning Points

### 1. Type-Safe Configuration

```java
@ConfigMapping(prefix = "app")
public interface AppConfig {
    String name();
    String version();
    Features features();

    interface Features {
        boolean authentication();
        boolean caching();
    }
}

// Usage
@Inject
AppConfig config;

String name = config.name();
boolean authEnabled = config.features().authentication();
```

### 2. Profile-Based Configuration

```properties
# Common configuration
app.name=My App

# Development profile
%dev.app.environment=development
%dev.quarkus.log.level=DEBUG

# Production profile
%prod.app.environment=production
%prod.quarkus.log.level=WARN
```

### 3. Property Injection

```java
@ConfigProperty(name = "app.name")
String appName;

@ConfigProperty(name = "app.debug", defaultValue = "false")
boolean debug;
```

### 4. Structured Logging

```java
private static final Logger LOG = Logger.getLogger(MyClass.class);

// Log levels
LOG.trace("Trace message");
LOG.debug("Debug message");
LOG.info("Info message");
LOG.warn("Warning message");
LOG.error("Error message", exception);

// Parameterized logging (efficient)
LOG.infof("User %s logged in", username);
LOG.debugf("Processing %d items", count);
```

### 5. Application Lifecycle

```java
@ApplicationScoped
public class ApplicationLifecycle {

    void onStart(@Observes StartupEvent ev) {
        // Initialization code
    }

    void onStop(@Observes ShutdownEvent ev) {
        // Cleanup code
    }
}
```

### 6. Health Checks

```java
@Liveness
@ApplicationScoped
public class LivenessCheck implements HealthCheck {
    @Override
    public HealthCheckResponse call() {
        return HealthCheckResponse.up("alive");
    }
}

@Readiness
@ApplicationScoped
public class ReadinessCheck implements HealthCheck {
    @Override
    public HealthCheckResponse call() {
        // Check if ready to serve requests
        return HealthCheckResponse.up("ready");
    }
}
```

## 🔧 Configuration Options

### Logging Configuration

```properties
# Root log level
quarkus.log.level=INFO

# Category-specific logging
quarkus.log.category."com.learning".level=DEBUG
quarkus.log.category."org.hibernate".level=WARN

# Console format
quarkus.log.console.format=%d{HH:mm:ss} %-5p [%c{2.}] %s%e%n
quarkus.log.console.color=true

# File logging
quarkus.log.file.enable=true
quarkus.log.file.path=logs/application.log
quarkus.log.file.rotation.max-file-size=10M
```

### Profile Selection

```bash
# Development (default in dev mode)
./mvnw quarkus:dev

# Test (automatic in tests)
./mvnw test

# Production
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar

# Custom profile
./mvnw quarkus:dev -Dquarkus.profile=custom
```

## 💡 Exercises

1. **Add a new configuration section** for API keys
2. **Create a custom health check** that checks external service
3. **Implement MDC logging** for request tracking
4. **Add metrics** to track configuration access
5. **Create a configuration validator** that runs on startup

## 🐛 Troubleshooting

### Configuration Not Loading

```bash
# Check configuration profile
./mvnw quarkus:dev -Dquarkus.log.category."io.quarkus.config".level=DEBUG
```

### Logs Not Appearing

```properties
# Ensure category is configured
quarkus.log.category."com.learning".level=DEBUG
```

### Health Check Failing

```bash
# Check health endpoint
curl http://localhost:8080/q/health -v
```

## ✅ Success Criteria

- ✅ Application starts and shows lifecycle logs
- ✅ All 16 tests pass
- ✅ Configuration endpoints return correct values
- ✅ Logging demonstrates all levels
- ✅ Health checks return UP status
- ✅ Different profiles work correctly

## ➡️ Next Steps

Continue to [Module 03: Dependency Injection](../../03-Dependency-Injection) to learn about CDI and bean management.

---

**Congratulations! You've mastered Quarkus configuration and logging!** 🎉
