# Hello Quarkus - Module 01 Implementation

A complete, working Quarkus application demonstrating the basics.

## 🎯 What This Project Demonstrates

- ✅ REST endpoints with JAX-RS
- ✅ Path parameters and query parameters
- ✅ JSON serialization/deserialization
- ✅ Logging with JBoss Logging
- ✅ Configuration with application.properties
- ✅ Unit testing with @QuarkusTest

## 📁 Project Structure

```
hello-quarkus/
├── src/
│   ├── main/
│   │   ├── java/com/learning/
│   │   │   ├── GreetingResource.java      # Plain text endpoints
│   │   │   ├── JsonGreetingResource.java  # JSON endpoints
│   │   │   └── Greeting.java              # POJO model
│   │   └── resources/
│   │       └── application.properties     # Configuration
│   └── test/
│       └── java/com/learning/
│           ├── GreetingResourceTest.java
│           └── JsonGreetingResourceTest.java
└── pom.xml
```

## 🚀 Running the Application

### Prerequisites

- Java 17+
- Maven 3.8+

### Steps

1. **Navigate to project directory:**
   ```bash
   cd 01-Introduction-to-Quarkus/hello-quarkus
   ```

2. **Run in development mode:**
   ```bash
   ./mvnw quarkus:dev
   ```

   Or on Windows:
   ```bash
   mvnw.cmd quarkus:dev
   ```

3. **Access the application:**
   - http://localhost:8080/hello
   - http://localhost:8080/q/dev-ui (Dev UI)

## 🧪 Testing the Endpoints

### Plain Text Endpoints

```bash
# Basic greeting
curl http://localhost:8080/hello
# Output: Hello from Quarkus!

# Greeting with name
curl http://localhost:8080/hello/Alice
# Output: Hello, Alice!

# Greeting with query parameters
curl "http://localhost:8080/hello/greet?name=Bob"
# Output: Hello, Bob!

# Greeting with title
curl "http://localhost:8080/hello/greet?name=Smith&title=Dr."
# Output: Hello, Dr. Smith!
```

### JSON Endpoints

```bash
# Get JSON greeting
curl http://localhost:8080/api/greetings
# Output: {"message":"Hello from Quarkus!","timestamp":"2025-11-11T..."}

# JSON greeting with name
curl http://localhost:8080/api/greetings/Charlie
# Output: {"message":"Hello, Charlie!","timestamp":"2025-11-11T..."}

# POST JSON
curl -X POST http://localhost:8080/api/greetings \
  -H "Content-Type: application/json" \
  -d '{"message":"Test Message"}'
# Output: {"message":"Echo: Test Message","timestamp":"2025-11-11T..."}
```

## 🧪 Running Tests

```bash
# Run all tests
./mvnw test

# Run specific test class
./mvnw test -Dtest=GreetingResourceTest

# Run tests with coverage
./mvnw verify
```

**Expected output:**
```
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
```

## 📦 Packaging the Application

### JVM Mode

```bash
# Package as JAR
./mvnw package

# Run the JAR
java -jar target/quarkus-app/quarkus-run.jar
```

### Native Mode (requires GraalVM)

```bash
# Build native executable (using Docker)
./mvnw package -Dnative -Dquarkus.native.container-build=true

# Run native executable
./target/hello-quarkus-1.0.0-runner
```

## 🎓 Learning Points

### 1. REST Resource Classes

```java
@Path("/hello")              // Base URL path
@Produces(MediaType.TEXT_PLAIN)  // Response type
public class GreetingResource {

    @GET                     // HTTP method
    public String hello() {  // Method handler
        return "Hello from Quarkus!";
    }
}
```

### 2. Path Parameters

```java
@GET
@Path("/{name}")                    // {name} is a path variable
public String greet(@PathParam("name") String name) {
    return "Hello, " + name + "!";
}
```

### 3. Query Parameters

```java
@GET
@Path("/greet")
public String greetWithTitle(
    @QueryParam("name") @DefaultValue("Guest") String name,
    @QueryParam("title") String title
) {
    // Handle query parameters
}
```

### 4. JSON Handling

```java
@Produces(MediaType.APPLICATION_JSON)  // Automatic JSON serialization
@Consumes(MediaType.APPLICATION_JSON)  // Automatic JSON deserialization
public class JsonGreetingResource {

    @GET
    public Greeting getGreeting() {
        return new Greeting("Hello!");  // Auto-converted to JSON
    }
}
```

### 5. Testing

```java
@QuarkusTest  // Starts Quarkus for testing
public class GreetingResourceTest {

    @Test
    public void testHelloEndpoint() {
        given()          // REST Assured DSL
          .when().get("/hello")
          .then()
             .statusCode(200)
             .body(is("Hello from Quarkus!"));
    }
}
```

## 🔍 Configuration

**application.properties** demonstrates:
- HTTP port configuration
- CORS settings
- Logging configuration
- Profile-specific settings (%dev, %test, %prod)

## 💡 Exercises

Try these modifications to practice:

1. **Add a new endpoint** that returns the current time
2. **Create a POST endpoint** that accepts a name and returns a greeting
3. **Add validation** to ensure names are not empty
4. **Implement a counter** that tracks how many times endpoints are called
5. **Add a new model class** for more complex JSON responses

## 🐛 Troubleshooting

### Port Already in Use
```properties
# Change port in application.properties
quarkus.http.port=9090
```

### Tests Failing
```bash
# Clean and rebuild
./mvnw clean package
```

### Dev Mode Not Starting
```bash
# Check Java version
java -version  # Should be 17+

# Check Maven version
mvn -version   # Should be 3.8+
```

## ✅ Success Criteria

You've successfully completed this module when:
- ✅ Application starts without errors
- ✅ All endpoints return correct responses
- ✅ All tests pass (8/8)
- ✅ You can modify and see live reload in action
- ✅ You understand the basic Quarkus structure

## ➡️ Next Steps

Continue to [Module 02: Quarkus Core](../../02-Quarkus-Core) to learn about configuration, logging, and application lifecycle.

---

**Congratulations on completing your first Quarkus application!** 🎉
