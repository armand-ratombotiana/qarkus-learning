# ⚙️ Module 02: Quarkus Core Concepts

> **Master configuration, logging, profiles, and application lifecycle**

## 📋 Module Overview

**Duration:** 3 hours
**Difficulty:** 🟢 Beginner
**Prerequisites:** Module 01 completed

### What You'll Learn
- ✅ Quarkus configuration system (properties, YAML, environment variables)
- ✅ Configuration profiles (dev, test, prod)
- ✅ Logging configuration and best practices
- ✅ Application lifecycle events
- ✅ CDI basics and bean lifecycle
- ✅ Health checks and metrics

---

## 🎓 Theory

### Configuration in Quarkus

Quarkus provides a powerful, unified configuration system based on **MicroProfile Config** and **SmallRye Config**.

#### Configuration Sources (Priority Order)

```
┌─────────────────────────────────────────┐
│  1. System Properties (highest)         │  -Dquarkus.http.port=9090
├─────────────────────────────────────────┤
│  2. Environment Variables               │  QUARKUS_HTTP_PORT=9090
├─────────────────────────────────────────┤
│  3. .env file                           │  QUARKUS_HTTP_PORT=9090
├─────────────────────────────────────────┤
│  4. application.properties (profile)    │  %prod.quarkus.http.port=9090
├─────────────────────────────────────────┤
│  5. application.properties              │  quarkus.http.port=8080
├─────────────────────────────────────────┤
│  6. META-INF/microprofile-config        │
└─────────────────────────────────────────┘
```

#### Configuration Formats

**1. Properties File (default)**
```properties
# application.properties
app.name=My Quarkus App
app.version=1.0.0
app.features=auth,logging,metrics
```

**2. YAML (requires quarkus-config-yaml extension)**
```yaml
# application.yaml
app:
  name: My Quarkus App
  version: 1.0.0
  features:
    - auth
    - logging
    - metrics
```

**3. Environment Variables**
```bash
export APP_NAME="My Quarkus App"
export APP_VERSION="1.0.0"
```

### Configuration Profiles

Quarkus supports three built-in profiles:

| Profile | Usage | Activated By |
|---------|-------|--------------|
| **dev** | Development | `./mvnw quarkus:dev` |
| **test** | Testing | Running JUnit tests |
| **prod** | Production | `java -jar app.jar` |

#### Profile-Specific Configuration

```properties
# Common configuration
quarkus.http.port=8080
app.greeting=Hello

# Development only
%dev.quarkus.http.port=8080
%dev.quarkus.log.level=DEBUG
%dev.app.greeting=Hello Developer

# Test only
%test.quarkus.http.port=8081
%test.quarkus.log.level=INFO

# Production only
%prod.quarkus.http.port=9090
%prod.quarkus.log.level=WARN
%prod.app.greeting=Hello User
```

### Logging in Quarkus

Quarkus uses **JBoss Logging** by default, which delegates to:
- **Development:** Console output with color
- **Production:** Structured logging (JSON optional)

#### Log Levels

```
ALL > TRACE > DEBUG > INFO > WARN > ERROR > FATAL > OFF
```

#### Configuration

```properties
# Root log level
quarkus.log.level=INFO

# Category-specific logging
quarkus.log.category."com.learning".level=DEBUG
quarkus.log.category."org.hibernate".level=WARN

# Console logging
quarkus.log.console.enable=true
quarkus.log.console.format=%d{HH:mm:ss} %-5p [%c{2.}] (%t) %s%e%n
quarkus.log.console.color=true

# File logging
quarkus.log.file.enable=true
quarkus.log.file.path=logs/application.log
quarkus.log.file.rotation.max-file-size=10M
quarkus.log.file.rotation.max-backup-index=5

# JSON logging (structured)
quarkus.log.console.json=false
%prod.quarkus.log.console.json=true
```

### Application Lifecycle

```
┌─────────────────────────────────────────────────┐
│  Application Startup                            │
│  ↓                                              │
│  1. Configuration loaded                        │
│  2. CDI container initialized                   │
│  3. @Observes StartupEvent fired                │
│  4. Application ready                           │
│  ↓                                              │
│  Application Running                            │
│  ↓                                              │
│  5. @Observes ShutdownEvent fired               │
│  6. Resources cleaned up                        │
│  7. Application stopped                         │
└─────────────────────────────────────────────────┘
```

---

## 💻 Hands-On: Configuration Deep Dive

### Project Setup

```bash
quarkus create app com.learning:quarkus-config-demo \
  --extension='rest,config-yaml' \
  --no-code

cd quarkus-config-demo
```

### 1. Basic Configuration

**application.properties:**

```properties
# Application metadata
app.name=Quarkus Configuration Demo
app.version=1.0.0
app.description=Learning Quarkus configuration

# Feature flags
app.features.authentication.enabled=true
app.features.caching.enabled=false
app.features.metrics.enabled=true

# Database configuration (for future modules)
app.database.max-connections=20
app.database.timeout=30s

# Logging
quarkus.log.level=INFO
quarkus.log.category."com.learning".level=DEBUG

# HTTP
quarkus.http.port=8080
quarkus.http.cors=true
```

### 2. Configuration Mapping

**Create `AppConfig.java`:**

```java
package com.learning.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import io.smallrye.config.WithName;

import java.util.Optional;

@ConfigMapping(prefix = "app")
public interface AppConfig {

    String name();
    String version();
    Optional<String> description();

    Features features();
    Database database();

    interface Features {
        Authentication authentication();
        Caching caching();

        @WithDefault("true")
        boolean metrics();

        interface Authentication {
            @WithDefault("false")
            boolean enabled();
        }

        interface Caching {
            @WithDefault("true")
            boolean enabled();

            @WithDefault("1h")
            String ttl();
        }
    }

    interface Database {
        @WithName("max-connections")
        @WithDefault("10")
        int maxConnections();

        @WithDefault("30s")
        String timeout();
    }
}
```

### 3. Using Configuration

**Create `ConfigResource.java`:**

```java
package com.learning;

import com.learning.config.AppConfig;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.HashMap;
import java.util.Map;

@Path("/config")
public class ConfigResource {

    @Inject
    AppConfig appConfig;

    @ConfigProperty(name = "app.name")
    String appName;

    @ConfigProperty(name = "app.environment", defaultValue = "unknown")
    String environment;

    @GET
    @Path("/info")
    @Produces(MediaType.APPLICATION_JSON)
    public Map<String, Object> getAppInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", appConfig.name());
        info.put("version", appConfig.version());
        info.put("description", appConfig.description().orElse("No description"));
        info.put("environment", environment);

        Map<String, Object> features = new HashMap<>();
        features.put("authentication", appConfig.features().authentication().enabled());
        features.put("caching", appConfig.features().caching().enabled());
        features.put("metrics", appConfig.features().metrics());
        info.put("features", features);

        return info;
    }

    @GET
    @Path("/database")
    @Produces(MediaType.APPLICATION_JSON)
    public Map<String, Object> getDatabaseConfig() {
        Map<String, Object> dbConfig = new HashMap<>();
        dbConfig.put("maxConnections", appConfig.database().maxConnections());
        dbConfig.put("timeout", appConfig.database().timeout());
        return dbConfig;
    }
}
```

### 4. Logging Examples

**Create `LoggingResource.java`:**

```java
package com.learning;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.jboss.logging.Logger;

@Path("/logging")
public class LoggingResource {

    private static final Logger LOG = Logger.getLogger(LoggingResource.class);

    @GET
    @Path("/demo")
    @Produces(MediaType.TEXT_PLAIN)
    public String demonstrateLogging(@QueryParam("level") String level) {

        LOG.trace("This is a TRACE message");
        LOG.debug("This is a DEBUG message");
        LOG.info("This is an INFO message");
        LOG.warn("This is a WARN message");
        LOG.error("This is an ERROR message");

        // Parameterized logging (efficient)
        String user = "Alice";
        LOG.infof("User %s accessed the logging demo", user);

        // Conditional logging
        if (LOG.isDebugEnabled()) {
            LOG.debug("Debug is enabled, performing detailed logging");
        }

        return "Logging demonstration complete. Check console output.";
    }

    @GET
    @Path("/error")
    @Produces(MediaType.TEXT_PLAIN)
    public String simulateError() {
        try {
            // Simulate an error
            throw new RuntimeException("Simulated error for logging demonstration");
        } catch (Exception e) {
            LOG.error("An error occurred", e);
            return "Error logged successfully";
        }
    }
}
```

### 5. Application Lifecycle

**Create `ApplicationLifecycle.java`:**

```java
package com.learning;

import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.jboss.logging.Logger;

@ApplicationScoped
public class ApplicationLifecycle {

    private static final Logger LOG = Logger.getLogger(ApplicationLifecycle.class);

    void onStart(@Observes StartupEvent ev) {
        LOG.info("==================================================");
        LOG.info("  Application is starting...");
        LOG.info("  Performing initialization tasks");
        LOG.info("==================================================");

        // Perform startup tasks
        // - Initialize caches
        // - Establish database connections
        // - Register scheduled tasks
    }

    void onStop(@Observes ShutdownEvent ev) {
        LOG.info("==================================================");
        LOG.info("  Application is shutting down...");
        LOG.info("  Performing cleanup tasks");
        LOG.info("==================================================");

        // Perform cleanup tasks
        // - Close database connections
        // - Flush caches
        // - Release resources
    }
}
```

---

## 🧪 Practical Lab

### Exercise 1: Profile-Specific Configuration

**Goal:** Configure different settings for dev, test, and prod profiles.

1. **Update `application.properties`:**

```properties
# Common
app.name=Quarkus Core Demo
quarkus.http.port=8080

# Development
%dev.app.environment=development
%dev.quarkus.log.level=DEBUG
%dev.app.features.debug-mode=true

# Test
%test.app.environment=test
%test.quarkus.log.level=INFO
%test.app.features.debug-mode=false

# Production
%prod.app.environment=production
%prod.quarkus.log.level=WARN
%prod.quarkus.http.port=9090
%prod.app.features.debug-mode=false
```

2. **Create endpoint to show current profile:**

```java
@GET
@Path("/profile")
@Produces(MediaType.APPLICATION_JSON)
public Map<String, String> getProfile() {
    Map<String, String> profile = new HashMap<>();
    profile.put("environment", environment);
    profile.put("activeProfile",
        System.getProperty("quarkus.profile", "unknown"));
    return profile;
}
```

3. **Test in different profiles:**

```bash
# Dev mode (default)
./mvnw quarkus:dev
curl http://localhost:8080/config/profile

# Test mode
./mvnw test

# Prod mode
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar
curl http://localhost:9090/config/profile
```

### Exercise 2: Custom Configuration Group

**Goal:** Create a custom configuration group for email settings.

1. **Add to `application.properties`:**

```properties
email.smtp.host=smtp.example.com
email.smtp.port=587
email.smtp.username=noreply@example.com
email.smtp.password=secret
email.from.address=noreply@example.com
email.from.name=Quarkus App
```

2. **Create `EmailConfig.java`:**

```java
@ConfigMapping(prefix = "email")
public interface EmailConfig {
    Smtp smtp();
    From from();

    interface Smtp {
        String host();
        int port();
        String username();
        String password();
    }

    interface From {
        String address();
        String name();
    }
}
```

3. **Create `EmailService.java`:**

```java
@ApplicationScoped
public class EmailService {

    @Inject
    EmailConfig emailConfig;

    private static final Logger LOG = Logger.getLogger(EmailService.class);

    public void sendEmail(String to, String subject, String body) {
        LOG.infof("Sending email to %s via %s:%d",
            to,
            emailConfig.smtp().host(),
            emailConfig.smtp().port()
        );
        // Email sending logic would go here
    }
}
```

### Exercise 3: Environment-Specific Logging

**Goal:** Configure different log outputs for different environments.

```properties
# Development - colorful console
%dev.quarkus.log.console.color=true
%dev.quarkus.log.console.format=%d{HH:mm:ss} %-5p [%c{2.}] (%t) %s%e%n

# Production - JSON logging
%prod.quarkus.log.console.json=true
%prod.quarkus.log.console.json.pretty-print=false

# File logging for production
%prod.quarkus.log.file.enable=true
%prod.quarkus.log.file.path=/var/log/quarkus/application.log
%prod.quarkus.log.file.rotation.max-file-size=10M
```

---

## 🧩 Challenge: Build a Health Check System

**Task:** Create a comprehensive health check system that:

1. Reports application health status
2. Checks configuration validity
3. Monitors resource availability
4. Provides detailed health metrics

**Requirements:**
- Use MicroProfile Health (add `quarkus-smallrye-health` extension)
- Create liveness and readiness probes
- Include custom health checks
- Return JSON health status

**Starter Code:**

```java
@Liveness
@ApplicationScoped
public class ApplicationHealthCheck implements HealthCheck {

    @Override
    public HealthCheckResponse call() {
        // Implement health logic
        return HealthCheckResponse
            .named("Application")
            .up()
            .build();
    }
}
```

See [solution/](./solution/) for complete implementation.

---

## 📝 Key Takeaways

✅ **Configuration is hierarchical** — system properties override environment variables override files
✅ **Profiles are powerful** — different configs for dev, test, prod
✅ **Type-safe config** — use `@ConfigMapping` for compile-time safety
✅ **Logging is flexible** — configure per-category, supports JSON
✅ **Lifecycle events** — hook into startup and shutdown
✅ **Health checks** — essential for cloud deployments

---

## 🔗 Additional Resources

- [Quarkus Configuration Guide](https://quarkus.io/guides/config)
- [MicroProfile Config Specification](https://github.com/eclipse/microprofile-config)
- [Quarkus Logging Guide](https://quarkus.io/guides/logging)
- [Application Lifecycle Events](https://quarkus.io/guides/lifecycle)

---

## ➡️ Next Steps

[Next Module: 03-Dependency-Injection](../03-Dependency-Injection) — Master CDI in Quarkus

---

<div align="center">

[⬅️ Previous Module](../01-Introduction-to-Quarkus) | [Back to Main](../README.md) | [Next Module ➡️](../03-Dependency-Injection)

</div>
