# 🎯 Module 01: Introduction to Quarkus

> **"Supersonic Subatomic Java"** — Meet the future of Java frameworks

## 📋 Module Overview

**Duration:** 2 hours
**Difficulty:** 🟢 Beginner
**Prerequisites:** Basic Java knowledge

### What You'll Learn
- ✅ What Quarkus is and why it matters
- ✅ How Quarkus compares to Spring Boot
- ✅ Developer mode and live coding features
- ✅ Creating your first Quarkus application
- ✅ Understanding Quarkus project structure

---

## 🎓 Theory

### What is Quarkus?

**Quarkus** is a Kubernetes-native Java framework tailored for GraalVM and HotSpot, crafted from best-of-breed Java libraries and standards. It's designed to make Java a leading platform in cloud-native, containerized environments.

#### Key Characteristics

```
┌─────────────────────────────────────────────────┐
│  🚀 SUPERSONIC                                  │
│  - Ultra-fast startup time (milliseconds)       │
│  - Instant hot reload in dev mode               │
│  - First request served immediately             │
├─────────────────────────────────────────────────┤
│  ⚛️  SUBATOMIC                                  │
│  - Minimal memory footprint                     │
│  - Efficient resource utilization               │
│  - Perfect for microservices                    │
├─────────────────────────────────────────────────┤
│  ☕ JAVA                                        │
│  - Built on standard Java APIs                  │
│  - Compatible with existing Java ecosystem      │
│  - Familiar development experience              │
└─────────────────────────────────────────────────┘
```

### Why Quarkus?

#### 1. **Container First Philosophy**

Traditional Java frameworks were built for long-running applications. Quarkus was designed from the ground up for containers and cloud:

```
Traditional Java Stack          Quarkus Stack
┌──────────────────┐           ┌──────────────────┐
│   Application    │           │   Application    │
├──────────────────┤           ├──────────────────┤
│   Framework      │ ───→      │   Optimized      │
│   (Heavy)        │           │   at Build Time  │
├──────────────────┤           ├──────────────────┤
│   JVM            │           │   Minimal JVM    │
│   (Full)         │           │   or Native      │
└──────────────────┘           └──────────────────┘
    ~136 MB RAM                    ~13 MB RAM
    ~9.5s startup                  ~0.042s startup
```

#### 2. **Build Time Magic**

Quarkus performs **build-time optimization** — doing at build time what traditional frameworks do at runtime:

```java
// Traditional Framework (Runtime)
@ApplicationStartup
public void init() {
    scanComponents();      // Done at startup
    parseAnnotations();    // Done at startup
    buildProxies();        // Done at startup
    initializeFramework(); // Done at startup
}

// Quarkus (Build Time)
// All of the above happens during Maven/Gradle build!
// Runtime just loads pre-processed bytecode
```

#### 3. **Developer Joy**

```bash
# Start dev mode
./mvnw quarkus:dev

# Make changes to your code...
# Save the file...
# 🎉 Changes reflected INSTANTLY (no rebuild needed!)
```

### Quarkus vs Spring Boot

| Feature | Quarkus | Spring Boot |
|---------|---------|-------------|
| **Startup Time (JVM)** | ~1 second | ~10 seconds |
| **Startup Time (Native)** | 0.016s | N/A (limited support) |
| **Memory Usage (JVM)** | ~70 MB | ~150 MB |
| **Memory Usage (Native)** | ~13 MB | N/A |
| **Hot Reload** | Built-in, instant | Requires DevTools, slower |
| **Standards-Based** | ✅ JAX-RS, CDI, JPA | ❌ Proprietary APIs |
| **Native Compilation** | ✅ First-class support | ⚠️ Experimental |
| **Cloud Native** | ✅ Purpose-built | ⚠️ Adapted |
| **Learning Curve** | Easy (standard Java) | Moderate (Spring-specific) |
| **Ecosystem Maturity** | Growing rapidly | Very mature |

### Architecture Overview

```
┌─────────────────────────────────────────────────────────┐
│                    YOUR APPLICATION                     │
├─────────────────────────────────────────────────────────┤
│  JAX-RS    CDI    JPA    JSON-B    Bean Validation     │  ← Standards
├─────────────────────────────────────────────────────────┤
│              QUARKUS EXTENSIONS LAYER                   │
│  (RESTEasy, Hibernate, Kafka, etc.)                    │
├─────────────────────────────────────────────────────────┤
│              QUARKUS CORE                               │
│  - Arc (CDI implementation)                            │
│  - Build time processing                               │
│  - Configuration                                       │
├─────────────────────────────────────────────────────────┤
│      JVM (HotSpot) or GraalVM Native Image             │
└─────────────────────────────────────────────────────────┘
```

---

## 💻 Hands-On: Your First Quarkus Application

### Method 1: Using Quarkus CLI (Recommended)

```bash
# Create a new project
quarkus create app com.learning:hello-quarkus \
  --extension='rest' \
  --no-code

cd hello-quarkus
```

### Method 2: Using Maven

```bash
mvn io.quarkus:quarkus-maven-plugin:3.15.1:create \
    -DprojectGroupId=com.learning \
    -DprojectArtifactId=hello-quarkus \
    -DclassName="com.learning.GreetingResource" \
    -Dpath="/hello"

cd hello-quarkus
```

### Method 3: Using code.quarkus.io

1. Visit [code.quarkus.io](https://code.quarkus.io)
2. Configure your project:
   - **Group:** com.learning
   - **Artifact:** hello-quarkus
   - **Build Tool:** Maven
   - **Extensions:** REST
3. Click "Generate your application"
4. Extract and open the project

### Project Structure

```
hello-quarkus/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/learning/
│   │   │       └── GreetingResource.java  ← Your REST endpoint
│   │   └── resources/
│   │       ├── application.properties     ← Configuration
│   │       └── META-INF/
│   │           └── resources/
│   │               └── index.html         ← Welcome page
│   └── test/
│       └── java/
│           └── com/learning/
│               ├── GreetingResourceTest.java
│               └── NativeGreetingResourceIT.java
├── pom.xml                                ← Maven dependencies
└── README.md
```

---

## 🔍 Code Walkthrough

### 1. The REST Resource

**File:** `src/main/java/com/learning/GreetingResource.java`

```java
package com.learning;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/hello")                              // 1️⃣ Base path
public class GreetingResource {

    @GET                                     // 2️⃣ HTTP GET method
    @Produces(MediaType.TEXT_PLAIN)         // 3️⃣ Response type
    public String hello() {
        return "Hello from Quarkus!";       // 4️⃣ Response body
    }
}
```

**Explanation:**
- 1️⃣ `@Path("/hello")`: Maps this class to `/hello` URL
- 2️⃣ `@GET`: Handles HTTP GET requests
- 3️⃣ `@Produces`: Specifies response content type
- 4️⃣ Returns plain text response

### 2. Configuration

**File:** `src/main/resources/application.properties`

```properties
# Application name
quarkus.application.name=hello-quarkus

# HTTP port (default: 8080)
quarkus.http.port=8080

# Enable dev mode features
quarkus.dev-ui.enabled=true

# Log level
quarkus.log.level=INFO
```

### 3. Maven POM

**Key dependencies in `pom.xml`:**

```xml
<dependencies>
    <!-- Quarkus REST (JAX-RS) -->
    <dependency>
        <groupId>io.quarkus</groupId>
        <artifactId>quarkus-rest</artifactId>
    </dependency>

    <!-- Quarkus Arc (CDI) -->
    <dependency>
        <groupId>io.quarkus</groupId>
        <artifactId>quarkus-arc</artifactId>
    </dependency>

    <!-- JUnit 5 for testing -->
    <dependency>
        <groupId>io.quarkus</groupId>
        <artifactId>quarkus-junit5</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

## 🚀 Running Your Application

### Development Mode (Live Coding)

```bash
./mvnw quarkus:dev
```

or (Windows):

```bash
mvnw.cmd quarkus:dev
```

**What happens:**
- Application starts in seconds
- Dev UI available at: `http://localhost:8080/q/dev`
- Live reload enabled
- Continuous testing active

**Test it:**

```bash
curl http://localhost:8080/hello
# Output: Hello from Quarkus!
```

### Production Mode (JVM)

```bash
# Package the application
./mvnw package

# Run the JAR
java -jar target/quarkus-app/quarkus-run.jar
```

### Native Mode (GraalVM)

```bash
# Build native executable
./mvnw package -Dnative

# Run native executable
./target/hello-quarkus-1.0.0-SNAPSHOT-runner
```

---

## 🎮 Exploring Dev Mode Features

### 1. Live Reload

Try this:

1. Start dev mode: `./mvnw quarkus:dev`
2. Open `GreetingResource.java`
3. Change the return message:
   ```java
   return "Hello from Quarkus - Modified!";
   ```
4. Save the file
5. Test immediately: `curl http://localhost:8080/hello`
6. 🎉 Changes reflected instantly!

### 2. Dev UI

Visit: `http://localhost:8080/q/dev-ui`

**Available panels:**
- 📊 Configuration
- 🔌 Extensions
- 🧪 Continuous Testing
- 📝 Endpoints
- 🗄️ Datasources (when configured)

### 3. Continuous Testing

In dev mode console, press `r` to run tests continuously:

```
Tests paused
Press [r] to resume, [o] Toggle test output, [:] for the terminal, [h] for more options>
```

### 4. Dev Services

Quarkus can automatically start Docker containers for databases, message brokers, etc. (covered in Module 06)

---

## 🧪 Practical Lab

### Exercise 1: Personalized Greeting

**Goal:** Add a path parameter to personalize the greeting

**Steps:**

1. Add a new method to `GreetingResource.java`:

```java
@GET
@Path("/{name}")
@Produces(MediaType.TEXT_PLAIN)
public String greet(@PathParam("name") String name) {
    return "Hello, " + name + "!";
}
```

2. Import the required class:
```java
import jakarta.ws.rs.PathParam;
```

3. Test:
```bash
curl http://localhost:8080/hello/Alice
# Output: Hello, Alice!
```

### Exercise 2: JSON Response

**Goal:** Return JSON instead of plain text

**Steps:**

1. Create a `Greeting` class:

```java
package com.learning;

public class Greeting {
    private String message;
    private String timestamp;

    public Greeting(String message, String timestamp) {
        this.message = message;
        this.timestamp = timestamp;
    }

    // Getters and setters
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}
```

2. Add a JSON endpoint:

```java
@GET
@Path("/json")
@Produces(MediaType.APPLICATION_JSON)
public Greeting helloJson() {
    return new Greeting(
        "Hello from Quarkus!",
        java.time.Instant.now().toString()
    );
}
```

3. Test:
```bash
curl http://localhost:8080/hello/json
# Output: {"message":"Hello from Quarkus!","timestamp":"2025-11-11T..."}
```

### Exercise 3: Query Parameters

**Goal:** Add optional query parameters

```java
@GET
@Path("/greet")
@Produces(MediaType.TEXT_PLAIN)
public String greetWithTitle(
    @QueryParam("name") @DefaultValue("Guest") String name,
    @QueryParam("title") String title
) {
    if (title != null && !title.isEmpty()) {
        return "Hello, " + title + " " + name + "!";
    }
    return "Hello, " + name + "!";
}
```

**Test:**
```bash
curl "http://localhost:8080/hello/greet?name=Smith&title=Dr."
# Output: Hello, Dr. Smith!
```

---

## 🧩 Challenge: Build a Simple REST API

**Task:** Create a "Motivational Quote" API with the following endpoints:

1. `GET /quotes/random` - Returns a random quote
2. `GET /quotes/{id}` - Returns a specific quote by ID
3. `GET /quotes` - Returns all quotes

**Requirements:**
- Use an in-memory list to store quotes
- Return JSON responses
- Include quote text and author

**Bonus:**
- Add `POST /quotes` to add new quotes
- Add error handling for invalid IDs

**Hint:** Start with this structure:

```java
public class Quote {
    private Long id;
    private String text;
    private String author;
    // Constructor, getters, setters
}
```

See [solution/](./solution/) for the complete implementation.

---

## 📝 Quiz

Test your knowledge! Answer these questions:

1. What are the three key characteristics of Quarkus?
2. How does Quarkus achieve faster startup times compared to traditional frameworks?
3. What command starts Quarkus in development mode?
4. What is the default HTTP port for Quarkus applications?
5. Which Java standard does Quarkus use for REST APIs?
6. What happens when you save a file in Quarkus dev mode?
7. Name three advantages of Quarkus over Spring Boot
8. What is the purpose of the Dev UI?
9. Which annotation maps a Java class to a URL path?
10. What is GraalVM native image compilation?

**Answers:** See [quiz.md](./quiz.md)

---

## 🎯 Key Takeaways

✅ **Quarkus = Fast + Lightweight + Developer-Friendly**
✅ **Build-time optimization** is the secret sauce
✅ **Live reload** makes development a breeze
✅ **Standards-based** (JAX-RS, CDI, JPA)
✅ **Cloud-native** by design
✅ **GraalVM native** for ultimate performance

---

## 🔗 Additional Resources

- [Quarkus Official Documentation](https://quarkus.io/guides/)
- [Creating Your First Application](https://quarkus.io/guides/getting-started)
- [Quarkus Dev Mode](https://quarkus.io/guides/maven-tooling#dev-mode)
- [Code with Quarkus](https://code.quarkus.io)

---

## ➡️ Next Steps

Congratulations! You've completed Module 01.

**Next Module:** [02-Quarkus-Core](../02-Quarkus-Core) — Deep dive into configuration, logging, and application lifecycle

---

<div align="center">

[⬅️ Back to Main](../README.md) | [Next Module ➡️](../02-Quarkus-Core)

</div>
