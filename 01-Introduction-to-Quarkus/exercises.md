# 🏋️ Module 01 Exercises: Introduction to Quarkus

Hands-on exercises to reinforce your Quarkus fundamentals.

---

## 📋 Prerequisites

- ✅ Completed [Module 01 README](./README.md)
- ✅ Java 17+ installed
- ✅ Maven 3.8+ installed
- ✅ IDE (IntelliJ IDEA, VS Code, or Eclipse)

---

## Exercise 1: Create Your First Quarkus Project

### Objective
Create a new Quarkus project and explore its structure.

### Steps

1. **Create a new project using Quarkus CLI:**
   ```bash
   quarkus create app com.learning:my-first-quarkus \
     --extension='rest' \
     --no-code
   cd my-first-quarkus
   ```

2. **Explore the project structure:**
   - Open the project in your IDE
   - Locate `pom.xml` and identify Quarkus dependencies
   - Find `application.properties`
   - Locate the `GreetingResource.java` file

3. **Start the application in dev mode:**
   ```bash
   ./mvnw quarkus:dev
   ```

4. **Access the application:**
   - Open browser: `http://localhost:8080`
   - Test the endpoint: `http://localhost:8080/hello`
   - Open Dev UI: `http://localhost:8080/q/dev-ui`

### Expected Output
```
Hello from Quarkus!
```

### Verification
- ✅ Application starts without errors
- ✅ You can access the welcome page
- ✅ The `/hello` endpoint returns a response
- ✅ Dev UI is accessible

---

## Exercise 2: Implement Path Parameters

### Objective
Enhance your REST endpoint to accept and use path parameters.

### Steps

1. **Add a personalized greeting endpoint:**

   Edit `GreetingResource.java`:
   ```java
   @GET
   @Path("/{name}")
   @Produces(MediaType.TEXT_PLAIN)
   public String greet(@PathParam("name") String name) {
       return "Hello, " + name + "!";
   }
   ```

2. **Add necessary import:**
   ```java
   import jakarta.ws.rs.PathParam;
   ```

3. **Test the endpoint:**
   ```bash
   curl http://localhost:8080/hello/Alice
   curl http://localhost:8080/hello/Bob
   curl http://localhost:8080/hello/Charlie
   ```

### Expected Output
```
Hello, Alice!
Hello, Bob!
Hello, Charlie!
```

### Verification
- ✅ Endpoint accepts dynamic path parameters
- ✅ Response includes the provided name
- ✅ No compilation errors

---

## Exercise 3: Return JSON Responses

### Objective
Create an endpoint that returns structured JSON data.

### Steps

1. **Create a `Greeting` model class:**

   Create `src/main/java/com/learning/Greeting.java`:
   ```java
   package com.learning;

   import java.time.Instant;

   public class Greeting {
       private String message;
       private String timestamp;
       private String language;

       public Greeting() {
           // Default constructor for JSON serialization
       }

       public Greeting(String message, String language) {
           this.message = message;
           this.timestamp = Instant.now().toString();
           this.language = language;
       }

       // Getters and setters
       public String getMessage() {
           return message;
       }

       public void setMessage(String message) {
           this.message = message;
       }

       public String getTimestamp() {
           return timestamp;
       }

       public void setTimestamp(String timestamp) {
           this.timestamp = timestamp;
       }

       public String getLanguage() {
           return language;
       }

       public void setLanguage(String language) {
           this.language = language;
       }
   }
   ```

2. **Add JSON endpoint to `GreetingResource.java`:**
   ```java
   @GET
   @Path("/json/{name}")
   @Produces(MediaType.APPLICATION_JSON)
   public Greeting greetJson(@PathParam("name") String name) {
       return new Greeting("Hello, " + name + "!", "en");
   }
   ```

3. **Test the endpoint:**
   ```bash
   curl http://localhost:8080/hello/json/Alice
   ```

### Expected Output
```json
{
  "message": "Hello, Alice!",
  "timestamp": "2025-11-11T10:30:45.123Z",
  "language": "en"
}
```

### Verification
- ✅ Response is valid JSON
- ✅ Includes message, timestamp, and language
- ✅ Content-Type header is `application/json`

---

## Exercise 4: Query Parameters

### Objective
Implement query parameters for flexible endpoint behavior.

### Steps

1. **Add endpoint with query parameters:**

   In `GreetingResource.java`:
   ```java
   @GET
   @Path("/greet")
   @Produces(MediaType.TEXT_PLAIN)
   public String greetWithParams(
       @QueryParam("name") @DefaultValue("Guest") String name,
       @QueryParam("title") String title,
       @QueryParam("lang") @DefaultValue("en") String language
   ) {
       String greeting = getGreetingByLanguage(language);

       if (title != null && !title.isEmpty()) {
           return greeting + ", " + title + " " + name + "!";
       }
       return greeting + ", " + name + "!";
   }

   private String getGreetingByLanguage(String lang) {
       return switch (lang.toLowerCase()) {
           case "es" -> "Hola";
           case "fr" -> "Bonjour";
           case "de" -> "Guten Tag";
           case "it" -> "Ciao";
           default -> "Hello";
       };
   }
   ```

2. **Add imports:**
   ```java
   import jakarta.ws.rs.QueryParam;
   import jakarta.ws.rs.DefaultValue;
   ```

3. **Test various combinations:**
   ```bash
   # Default guest
   curl "http://localhost:8080/hello/greet"

   # With name
   curl "http://localhost:8080/hello/greet?name=Alice"

   # With title
   curl "http://localhost:8080/hello/greet?name=Smith&title=Dr."

   # Different language
   curl "http://localhost:8080/hello/greet?name=Alice&lang=es"

   # All parameters
   curl "http://localhost:8080/hello/greet?name=García&title=Prof.&lang=es"
   ```

### Expected Output
```
Hello, Guest!
Hello, Alice!
Hello, Dr. Smith!
Hola, Alice!
Hola, Prof. García!
```

### Verification
- ✅ Default values work when parameters are omitted
- ✅ All query parameters are processed correctly
- ✅ Language switching works

---

## Exercise 5: Configuration Properties

### Objective
Use application properties to configure your application.

### Steps

1. **Add properties to `application.properties`:**
   ```properties
   # Greeting configuration
   greeting.message=Welcome to Quarkus
   greeting.default-name=Developer
   greeting.languages=en,es,fr,de,it

   # Application metadata
   app.version=1.0.0
   app.author=Your Name
   ```

2. **Create a configuration class:**

   Create `src/main/java/com/learning/GreetingConfig.java`:
   ```java
   package com.learning;

   import io.smallrye.config.ConfigMapping;

   @ConfigMapping(prefix = "greeting")
   public interface GreetingConfig {
       String message();
       String defaultName();
       String languages();
   }
   ```

3. **Inject configuration in `GreetingResource.java`:**
   ```java
   @Inject
   GreetingConfig config;

   @GET
   @Path("/configured")
   @Produces(MediaType.TEXT_PLAIN)
   public String configuredGreeting() {
       return config.message() + ", " + config.defaultName() + "!";
   }
   ```

4. **Add import:**
   ```java
   import jakarta.inject.Inject;
   ```

5. **Test:**
   ```bash
   curl http://localhost:8080/hello/configured
   ```

### Expected Output
```
Welcome to Quarkus, Developer!
```

### Verification
- ✅ Configuration values are injected correctly
- ✅ Application uses properties from `application.properties`
- ✅ Can modify behavior by changing properties

---

## Exercise 6: Live Reload Practice

### Objective
Experience Quarkus's live reload capability.

### Steps

1. **Ensure dev mode is running:**
   ```bash
   ./mvnw quarkus:dev
   ```

2. **Make changes without restarting:**
   - Change the message in any endpoint
   - Add a new endpoint
   - Modify the `Greeting` class

3. **Test immediately after saving:**
   ```bash
   curl http://localhost:8080/hello
   ```

4. **Track reload time:**
   - Watch the console for reload messages
   - Note how fast changes are reflected

### Expected Behavior
- ✅ Changes appear within 1-2 seconds
- ✅ No manual restart needed
- ✅ Console shows "Restarting..." and "Restarted in Xms"

---

## 🏆 Challenge: Build a Complete Info API

### Objective
Create a comprehensive API that demonstrates all concepts learned.

### Requirements

Create an API with the following endpoints:

1. **GET /api/info** — Application information
   ```json
   {
     "name": "My Quarkus App",
     "version": "1.0.0",
     "author": "Your Name",
     "quarkusVersion": "3.15.1"
   }
   ```

2. **GET /api/greet/{name}** — Personalized greeting
   - Accept `lang` query parameter (en, es, fr, de, it)
   - Return JSON with greeting and metadata

3. **GET /api/time** — Current server time
   ```json
   {
     "timestamp": "2025-11-11T10:30:45.123Z",
     "timezone": "UTC",
     "formatted": "November 11, 2025 10:30:45 AM"
   }
   ```

4. **GET /api/calculate?a=5&b=3&op=add** — Simple calculator
   - Operations: add, subtract, multiply, divide
   - Return result as JSON

### Bonus Points
- ✅ Add input validation
- ✅ Handle errors gracefully
- ✅ Add unit tests
- ✅ Use configuration properties
- ✅ Create proper response models

### Solution
See [solution/challenge/](./solution/challenge/) for reference implementation.

---

## 📊 Self-Assessment Checklist

After completing these exercises, you should be able to:

- [ ] Create a new Quarkus project
- [ ] Start Quarkus in dev mode
- [ ] Create REST endpoints with JAX-RS
- [ ] Use path parameters and query parameters
- [ ] Return JSON responses
- [ ] Work with configuration properties
- [ ] Experience live reload in action
- [ ] Navigate the Dev UI
- [ ] Test endpoints with curl or browser
- [ ] Understand basic Quarkus project structure

---

## 🔗 Additional Practice

Want more practice? Try these:

1. **Create a TODO API:**
   - Add, list, update, delete TODOs
   - Use in-memory storage

2. **Build a Weather API:**
   - Mock weather data
   - Query by city name
   - Return temperature, conditions

3. **Implement a Quote API:**
   - Random quotes
   - Quotes by category
   - Add new quotes

---

<div align="center">

[⬅️ Back to Module 01](./README.md) | [Solutions 💡](./solution/)

</div>
