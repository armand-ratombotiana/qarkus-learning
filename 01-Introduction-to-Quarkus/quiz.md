# 📝 Module 01 Quiz: Introduction to Quarkus

Test your understanding of Quarkus fundamentals!

---

## Questions

### 1. What are the three key characteristics of Quarkus?

**Options:**
- A) Fast, Expensive, Complex
- B) Supersonic, Subatomic, Java
- C) Slow, Heavy, Python
- D) Container-first, Python-based, Monolithic

<details>
<summary>✅ Answer</summary>

**B) Supersonic, Subatomic, Java**

Quarkus is marketed as "Supersonic Subatomic Java" — emphasizing its ultra-fast startup (Supersonic), minimal memory footprint (Subatomic), and Java-based nature.
</details>

---

### 2. How does Quarkus achieve faster startup times compared to traditional frameworks?

**Options:**
- A) By using Python instead of Java
- B) By performing optimizations at build time rather than runtime
- C) By removing all features
- D) By running on older Java versions

<details>
<summary>✅ Answer</summary>

**B) By performing optimizations at build time rather than runtime**

Quarkus moves heavy processing (classpath scanning, annotation processing, proxy generation) to build time, so the runtime only loads pre-optimized bytecode.
</details>

---

### 3. What command starts Quarkus in development mode with live reload?

**Options:**
- A) `./mvnw spring-boot:run`
- B) `./mvnw quarkus:dev`
- C) `java -jar app.jar`
- D) `./mvnw compile`

<details>
<summary>✅ Answer</summary>

**B) `./mvnw quarkus:dev`**

This command starts Quarkus in development mode with live reload, continuous testing, and Dev UI enabled.
</details>

---

### 4. What is the default HTTP port for Quarkus applications?

**Options:**
- A) 3000
- B) 8080
- C) 9090
- D) 8888

<details>
<summary>✅ Answer</summary>

**B) 8080**

By default, Quarkus applications listen on port 8080. You can change this in `application.properties` with `quarkus.http.port`.
</details>

---

### 5. Which Java standard does Quarkus use for REST APIs?

**Options:**
- A) Spring MVC
- B) Servlet API
- C) JAX-RS (Jakarta RESTful Web Services)
- D) JavaServer Faces (JSF)

<details>
<summary>✅ Answer</summary>

**C) JAX-RS (Jakarta RESTful Web Services)**

Quarkus uses JAX-RS, a standard Java API for RESTful web services, implemented through RESTEasy.
</details>

---

### 6. What happens when you save a Java file in Quarkus dev mode?

**Options:**
- A) Nothing — you must restart the application
- B) The application automatically reloads with your changes
- C) You must manually run `mvn compile`
- D) The application crashes

<details>
<summary>✅ Answer</summary>

**B) The application automatically reloads with your changes**

Quarkus dev mode features live reload — changes are detected and applied instantly without manual restarts.
</details>

---

### 7. Which of the following is an advantage of Quarkus over Spring Boot?

**Options:**
- A) Slower startup time
- B) Higher memory consumption
- C) Native compilation with GraalVM out of the box
- D) Proprietary, non-standard APIs

<details>
<summary>✅ Answer</summary>

**C) Native compilation with GraalVM out of the box**

Quarkus provides first-class support for GraalVM native image compilation, while Spring Boot's support is experimental.
</details>

---

### 8. What is the purpose of the Quarkus Dev UI?

**Options:**
- A) To deploy applications to production
- B) To provide a dashboard for monitoring, configuration, and testing during development
- C) To compile Java code
- D) To replace your IDE

<details>
<summary>✅ Answer</summary>

**B) To provide a dashboard for monitoring, configuration, and testing during development**

The Dev UI (accessible at `/q/dev-ui`) provides helpful development tools including configuration inspection, continuous testing, and extension management.
</details>

---

### 9. Which annotation maps a Java class to a URL path in JAX-RS?

**Options:**
- A) `@RestController`
- B) `@RequestMapping`
- C) `@Path`
- D) `@Route`

<details>
<summary>✅ Answer</summary>

**C) `@Path`**

The `@Path` annotation from JAX-RS maps a resource class or method to a URL path.
</details>

---

### 10. What is GraalVM native image compilation?

**Options:**
- A) Running Java code in a virtual machine
- B) Converting Java bytecode to platform-specific native executable
- C) A new Java syntax
- D) A cloud deployment method

<details>
<summary>✅ Answer</summary>

**B) Converting Java bytecode to platform-specific native executable**

GraalVM native image compilation ahead-of-time compiles Java applications into standalone native executables, resulting in ultra-fast startup and minimal memory footprint.
</details>

---

## Bonus Questions

### 11. What is the typical startup time for a Quarkus native application?

<details>
<summary>✅ Answer</summary>

**Around 0.016-0.042 seconds (16-42 milliseconds)**

Native Quarkus applications can start in a fraction of a second, compared to traditional Java applications that take several seconds.
</details>

---

### 12. Which file contains Quarkus application configuration?

<details>
<summary>✅ Answer</summary>

**`src/main/resources/application.properties`**

This is the default configuration file for Quarkus applications, though you can also use YAML format or environment variables.
</details>

---

### 13. Name three ways to create a new Quarkus project.

<details>
<summary>✅ Answer</summary>

1. **Quarkus CLI:** `quarkus create app`
2. **Maven:** `mvn io.quarkus:quarkus-maven-plugin:create`
3. **Web UI:** Visit [code.quarkus.io](https://code.quarkus.io)
</details>

---

## Scoring

- **10-13 correct:** 🏆 Quarkus Expert! You're ready for the next module.
- **7-9 correct:** 🌟 Great job! Review the concepts you missed.
- **4-6 correct:** 📚 Good start! Re-read the theory section.
- **0-3 correct:** 🔄 Go through the module again and practice the exercises.

---

<div align="center">

[⬅️ Back to Module 01](./README.md)

</div>
