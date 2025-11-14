# 🛠️ Module 01: Step-by-Step Implementation Guide

This guide walks you through **building and testing** the Module 01 project from scratch.

---

## 📋 Prerequisites Checklist

Before starting, verify you have:

```bash
# Check Java (need 17+)
java -version

# Check Maven (need 3.8+)
mvn -version

# Check Docker (optional, for native builds)
docker --version
```

✅ All green? Let's go!

---

## 🚀 Step 1: Create Project Using Quarkus CLI (Option A)

```bash
# Navigate to Module 01 directory
cd 01-Introduction-to-Quarkus

# Create project with Quarkus CLI
quarkus create app com.learning:hello-quarkus \
  --extension='rest,rest-jackson' \
  --no-code

cd hello-quarkus
```

---

## 🚀 Step 1: Create Project Using Maven (Option B)

```bash
# Navigate to Module 01 directory
cd 01-Introduction-to-Quarkus

# Create project with Maven
mvn io.quarkus:quarkus-maven-plugin:3.15.1:create \
    -DprojectGroupId=com.learning \
    -DprojectArtifactId=hello-quarkus \
    -Dextensions="rest,rest-jackson"

cd hello-quarkus
```

---

## 🚀 Step 1: Use Pre-built Project (Option C - Easiest!)

The project is **already created** for you in this directory!

```bash
cd 01-Introduction-to-Quarkus/hello-quarkus
```

---

## 📝 Step 2: Verify Project Structure

```bash
# List project structure
tree /F   # Windows
# or
find . -type f  # macOS/Linux
```

**Expected structure:**
```
hello-quarkus/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/learning/
│   │   │   ├── GreetingResource.java
│   │   │   ├── JsonGreetingResource.java
│   │   │   └── Greeting.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/learning/
│           ├── GreetingResourceTest.java
│           └── JsonGreetingResourceTest.java
```

---

## 🔨 Step 3: Build the Project

```bash
# Clean and compile
./mvnw clean compile

# Windows users:
mvnw.cmd clean compile
```

**Expected output:**
```
[INFO] BUILD SUCCESS
[INFO] Total time:  XX.XXX s
```

❌ **If build fails:** Check Java version and Maven installation

---

## 🧪 Step 4: Run Tests

```bash
# Run all tests
./mvnw test
```

**Expected output:**
```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.learning.GreetingResourceTest
...
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] Running com.learning.JsonGreetingResourceTest
...
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

✅ **All 8 tests passing? Perfect!**

---

## 🚦 Step 5: Start Development Mode

```bash
# Start Quarkus in dev mode
./mvnw quarkus:dev
```

**Expected output:**
```
__  ____  __  _____   ___  __ ____  ______
 --/ __ \/ / / / _ | / _ \/ //_/ / / / __/
 -/ /_/ / /_/ / __ |/ , _/ ,< / /_/ /\ \
--\___\_\____/_/ |_/_/|_/_/|_|\____/___/

2025-11-11 10:30:45,123 INFO  [io.quarkus] (Quarkus Main Thread) hello-quarkus 1.0.0 on JVM (powered by Quarkus 3.15.1) started in 1.234s. Listening on: http://localhost:8080

2025-11-11 10:30:45,124 INFO  [io.quarkus] (Quarkus Main Thread) Profile dev activated. Live Coding activated.
2025-11-11 10:30:45,125 INFO  [io.quarkus] (Quarkus Main Thread) Installed features: [cdi, rest, rest-jackson, smallrye-context-propagation, vertx]
```

✅ **Application started!**

---

## 🧪 Step 6: Test Endpoints Manually

### Test 1: Basic Hello Endpoint

Open new terminal:

```bash
curl http://localhost:8080/hello
```

**Expected:** `Hello from Quarkus!`

### Test 2: Greeting with Name

```bash
curl http://localhost:8080/hello/Alice
```

**Expected:** `Hello, Alice!`

### Test 3: Query Parameters

```bash
curl "http://localhost:8080/hello/greet?name=Bob&title=Dr."
```

**Expected:** `Hello, Dr. Bob!`

### Test 4: JSON Endpoint

```bash
curl http://localhost:8080/api/greetings
```

**Expected:**
```json
{
  "message": "Hello from Quarkus!",
  "timestamp": "2025-11-11T10:30:45.123Z"
}
```

### Test 5: POST JSON

```bash
curl -X POST http://localhost:8080/api/greetings \
  -H "Content-Type: application/json" \
  -d '{"message":"Test"}'
```

**Expected:**
```json
{
  "message": "Echo: Test",
  "timestamp": "2025-11-11T10:30:45.456Z"
}
```

✅ **All endpoints working? Excellent!**

---

## 🎨 Step 7: Experience Live Reload

**Keep dev mode running**, then:

1. **Open** `src/main/java/com/learning/GreetingResource.java`

2. **Change line 22:**
   ```java
   // FROM:
   return "Hello from Quarkus!";

   // TO:
   return "Hello from Quarkus - LIVE RELOAD!";
   ```

3. **Save the file**

4. **Test immediately:**
   ```bash
   curl http://localhost:8080/hello
   ```

**Expected:** `Hello from Quarkus - LIVE RELOAD!`

🎉 **No restart needed! That's live reload!**

---

## 🌐 Step 8: Explore Dev UI

1. **Open browser:** http://localhost:8080/q/dev-ui

2. **Explore sections:**
   - 📊 **Configuration** - View all properties
   - 🔌 **Extensions** - Installed Quarkus extensions
   - 🧪 **Continuous Testing** - Auto-run tests
   - 📝 **Endpoints** - All REST endpoints

---

## 📦 Step 9: Package the Application

### JVM Mode (Fast, Standard Java)

```bash
# Stop dev mode (Ctrl+C)

# Package as JAR
./mvnw package

# Check output
ls -lh target/quarkus-app/quarkus-run.jar
```

**Run packaged app:**
```bash
java -jar target/quarkus-app/quarkus-run.jar
```

### Native Mode (Ultra-fast, requires Docker)

```bash
# Build native executable
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

⏱️ **This takes 3-5 minutes** (first time longer)

**Run native app:**
```bash
./target/hello-quarkus-1.0.0-runner
```

**Compare startup times:**
- JVM: ~1-2 seconds
- Native: ~0.016 seconds (62x faster!)

---

## 🐛 Common Issues & Solutions

### Issue 1: Port 8080 Already in Use

**Solution:** Change port in `application.properties`
```properties
quarkus.http.port=9090
```

### Issue 2: Maven Command Not Found

**Solution:**
```bash
# Use wrapper
./mvnw clean package

# Or install Maven
# macOS: brew install maven
# Windows: choco install maven
```

### Issue 3: Tests Failing

**Solution:**
```bash
# Clean everything
./mvnw clean

# Rebuild
./mvnw compile

# Run tests
./mvnw test
```

### Issue 4: Java Version Mismatch

**Solution:**
```bash
# Check version
java -version

# Need Java 17+? Download from:
# https://adoptium.net/
```

---

## ✅ Verification Checklist

Mark each as you complete:

- [ ] Project builds successfully (`mvnw clean compile`)
- [ ] All 8 tests pass (`mvnw test`)
- [ ] Dev mode starts without errors
- [ ] All 5 endpoints return correct responses
- [ ] Live reload works
- [ ] Dev UI accessible at `/q/dev-ui`
- [ ] Application packages as JAR
- [ ] Can run packaged JAR

---

## 🎯 Success Criteria

You've **successfully completed** Module 01 when:

1. ✅ **Build:** `./mvnw clean package` succeeds
2. ✅ **Tests:** 8/8 tests pass
3. ✅ **Run:** Application starts in dev mode
4. ✅ **Endpoints:** All 5 endpoints work correctly
5. ✅ **Live Reload:** Code changes reflect immediately
6. ✅ **Understanding:** You know what each file does

---

## 📊 Performance Metrics

Track these metrics for your implementation:

| Metric | Target | Your Result |
|--------|--------|-------------|
| Build time | < 30s | ______ |
| Test execution | < 10s | ______ |
| Dev mode startup | < 3s | ______ |
| First response | < 100ms | ______ |
| All tests passing | 8/8 | ______ |

---

## 🎓 What You Learned

After completing this module, you can:

- ✅ Create a Quarkus project
- ✅ Define REST endpoints with JAX-RS
- ✅ Handle path and query parameters
- ✅ Work with JSON serialization
- ✅ Write and run tests with @QuarkusTest
- ✅ Use live reload in development
- ✅ Configure Quarkus applications
- ✅ Package and run Quarkus apps

---

## 📚 Code Deep Dive

### Understanding GreetingResource.java

```java
@Path("/hello")                    // 1. Base URL mapping
@Produces(MediaType.TEXT_PLAIN)    // 2. Default response type
public class GreetingResource {

    private static final Logger LOG = Logger.getLogger(GreetingResource.class);

    @GET                           // 3. HTTP GET method
    public String hello() {        // 4. Method handler
        LOG.info("Hello endpoint called");
        return "Hello from Quarkus!";
    }
}
```

**Explanation:**
1. Maps all methods in this class to `/hello`
2. Returns plain text by default
3. This method handles GET requests to `/hello`
4. Returns string directly (converted to HTTP response)

### Understanding Tests

```java
@QuarkusTest                       // 1. Starts Quarkus
public class GreetingResourceTest {

    @Test                          // 2. JUnit 5 test
    public void testHelloEndpoint() {
        given()                    // 3. REST Assured DSL
          .when().get("/hello")    // 4. HTTP GET request
          .then()                  // 5. Assertions
             .statusCode(200)      // 6. Check status
             .body(is("Hello from Quarkus!"));  // 7. Check body
    }
}
```

---

## ➡️ Next Steps

Now that you've completed Module 01:

1. **Experiment:** Try modifying the code
2. **Challenges:** Complete exercises in exercises.md
3. **Quiz:** Test your knowledge in quiz.md
4. **Move On:** Start [Module 02: Quarkus Core](../../02-Quarkus-Core)

---

## 💡 Pro Tips

1. **Always use dev mode** during development (`quarkus:dev`)
2. **Press 'r' in dev mode** to run tests
3. **Check Dev UI** for configuration and debugging
4. **Use live reload** to see changes instantly
5. **Write tests first** (TDD approach)

---

**Congratulations! You've built, tested, and run your first Quarkus application!** 🎉

Ready for more? Continue to [Module 02](../../02-Quarkus-Core) →
