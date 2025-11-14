# 📋 Quarkus Quick Reference Cheat Sheet

## 🚀 CLI Commands

### Project Creation

```bash
# Create new project
quarkus create app com.example:myapp

# Create with specific extensions
quarkus create app com.example:myapp --extension='rest,hibernate-orm-panache,jdbc-postgresql'

# List available extensions
quarkus ext list

# Add extension to existing project
quarkus ext add hibernate-orm-panache

# Remove extension
quarkus ext remove hibernate-orm-panache
```

### Development

```bash
# Start dev mode (live reload)
./mvnw quarkus:dev

# Dev mode with debug port
./mvnw quarkus:dev -Ddebug=5005

# Build application
./mvnw package

# Build native image
./mvnw package -Dnative

# Run tests
./mvnw test

# Clean build
./mvnw clean package
```

---

## 🔧 Configuration

### application.properties

```properties
# HTTP
quarkus.http.port=8080
quarkus.http.host=0.0.0.0
quarkus.http.cors=true

# Logging
quarkus.log.level=INFO
quarkus.log.category."com.example".level=DEBUG
quarkus.log.console.json=false

# Profiles
%dev.quarkus.log.level=DEBUG
%test.quarkus.log.level=INFO
%prod.quarkus.log.level=WARN

# Database (PostgreSQL)
quarkus.datasource.db-kind=postgresql
quarkus.datasource.username=postgres
quarkus.datasource.password=secret
quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/mydb

# Hibernate ORM
quarkus.hibernate-orm.database.generation=drop-and-create
quarkus.hibernate-orm.log.sql=true

# Flyway
quarkus.flyway.migrate-at-start=true

# OpenAPI/Swagger
quarkus.swagger-ui.always-include=true
quarkus.swagger-ui.path=/swagger-ui
```

---

## 🌐 JAX-RS / REST

### Basic Resource

```java
@Path("/api/items")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ItemResource {

    @GET
    public List<Item> getAll() {
        return Item.listAll();
    }

    @GET
    @Path("/{id}")
    public Item getById(@PathParam("id") Long id) {
        return Item.findById(id);
    }

    @POST
    public Response create(@Valid Item item) {
        item.persist();
        return Response.status(201).entity(item).build();
    }

    @PUT
    @Path("/{id}")
    public Item update(@PathParam("id") Long id, @Valid Item item) {
        Item entity = Item.findById(id);
        entity.name = item.name;
        return entity;
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        Item.deleteById(id);
        return Response.noContent().build();
    }
}
```

### Path & Query Parameters

```java
// Path parameter
@GET
@Path("/{id}")
public Item get(@PathParam("id") Long id) { }

// Query parameter
@GET
public List<Item> search(@QueryParam("q") String query) { }

// Multiple query params with defaults
@GET
public List<Item> list(
    @QueryParam("page") @DefaultValue("0") int page,
    @QueryParam("size") @DefaultValue("10") int size
) { }

// Header parameter
@GET
public Response get(@HeaderParam("Authorization") String auth) { }
```

---

## 💉 Dependency Injection (CDI)

### Bean Scopes

```java
// Application-scoped (singleton)
@ApplicationScoped
public class MyService { }

// Request-scoped (new instance per request)
@RequestScoped
public class RequestService { }

// Singleton (eager initialization)
@Singleton
public class CacheService { }

// Dependent (new instance for each injection point)
@Dependent
public class Helper { }
```

### Injection

```java
// Field injection
@Inject
MyService service;

// Constructor injection (recommended)
@Inject
public MyResource(MyService service) {
    this.service = service;
}

// Qualifier
@Inject
@Named("special")
MyService specialService;
```

---

## 🗄️ Panache (ORM)

### Entity (ActiveRecord Pattern)

```java
@Entity
public class Person extends PanacheEntity {
    public String name;
    public LocalDate birth;

    public static Person findByName(String name) {
        return find("name", name).firstResult();
    }

    public static List<Person> findAlive() {
        return list("status", Status.ALIVE);
    }
}

// Usage
Person person = new Person();
person.name = "Alice";
person.persist();

Person found = Person.findById(1L);
List<Person> all = Person.listAll();
Person.deleteById(1L);
```

### Repository Pattern

```java
@ApplicationScoped
public class PersonRepository implements PanacheRepository<Person> {

    public Person findByName(String name) {
        return find("name", name).firstResult();
    }

    public List<Person> findByAge(int age) {
        return list("age", age);
    }
}

// Usage
@Inject
PersonRepository repo;

Person person = repo.findByName("Alice");
repo.persist(person);
```

---

## ✅ Bean Validation

```java
public class User {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 50)
    private String name;

    @Email
    @NotBlank
    private String email;

    @Min(18)
    @Max(120)
    private int age;

    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$")
    private String phone;

    @NotNull
    @Past
    private LocalDate birthDate;
}
```

---

## 🔐 Security

### JWT Authentication

```properties
# application.properties
mp.jwt.verify.publickey.location=publicKey.pem
mp.jwt.verify.issuer=https://example.com/issuer
```

```java
@Path("/secure")
public class SecureResource {

    @GET
    @RolesAllowed("admin")
    public String adminOnly() {
        return "Admin area";
    }

    @GET
    @RolesAllowed({"user", "admin"})
    public String userArea() {
        return "User area";
    }

    @Inject
    JsonWebToken jwt;

    @GET
    @Path("/me")
    public String me() {
        return jwt.getName();
    }
}
```

---

## 🔄 Reactive Programming

### Mutiny Uni (single item)

```java
@GET
@Path("/{id}")
public Uni<Item> getById(@PathParam("id") Long id) {
    return Item.findById(id);
}

// Chaining
return userService.findById(id)
    .onItem().transform(user -> user.name)
    .onFailure().recoverWithItem("Unknown");
```

### Mutiny Multi (stream)

```java
@GET
@Produces(MediaType.SERVER_SENT_EVENTS)
public Multi<String> stream() {
    return Multi.createFrom().items("a", "b", "c");
}

// From publisher
return Multi.createFrom().publisher(
    Flowable.interval(1, TimeUnit.SECONDS)
        .map(i -> "tick " + i)
);
```

---

## 📬 Reactive Messaging (Kafka)

### Producer

```java
@ApplicationScoped
public class PriceProducer {

    @Outgoing("price-out")
    public Multi<Double> generate() {
        return Multi.createFrom().ticks().every(Duration.ofSeconds(1))
            .map(x -> Math.random());
    }
}
```

### Consumer

```java
@ApplicationScoped
public class PriceConsumer {

    @Incoming("price-in")
    public void consume(Double price) {
        System.out.println("Received: " + price);
    }
}
```

**application.properties:**

```properties
mp.messaging.outgoing.price-out.connector=smallrye-kafka
mp.messaging.outgoing.price-out.topic=prices
mp.messaging.incoming.price-in.connector=smallrye-kafka
mp.messaging.incoming.price-in.topic=prices
```

---

## 🧪 Testing

### Basic Test

```java
@QuarkusTest
public class GreetingResourceTest {

    @Test
    public void testHelloEndpoint() {
        given()
            .when().get("/hello")
            .then()
            .statusCode(200)
            .body(is("Hello"));
    }
}
```

### With Mocks

```java
@QuarkusTest
public class MyServiceTest {

    @InjectMock
    ExternalService externalService;

    @Test
    public void testWithMock() {
        Mockito.when(externalService.getData())
            .thenReturn("mocked data");

        given()
            .when().get("/api/data")
            .then()
            .statusCode(200)
            .body(is("mocked data"));
    }
}
```

### Native Tests

```java
@NativeImageTest
public class NativeGreetingResourceIT extends GreetingResourceTest {
    // Tests will run against native image
}
```

---

## 🐳 Docker & Kubernetes

### Docker Build

```bash
# JVM mode
docker build -f src/main/docker/Dockerfile.jvm -t my-app:jvm .

# Native mode
docker build -f src/main/docker/Dockerfile.native -t my-app:native .

# Run
docker run -i --rm -p 8080:8080 my-app:jvm
```

### Kubernetes Deployment

```bash
# Add Kubernetes extension
quarkus ext add kubernetes

# Generate manifests
./mvnw package

# Apply to cluster
kubectl apply -f target/kubernetes/kubernetes.yml
```

---

## 🔍 Health & Metrics

### Health Checks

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
        // Check database, external services
        return HealthCheckResponse.up("ready");
    }
}
```

**Endpoints:**
- `/q/health/live` - Liveness probe
- `/q/health/ready` - Readiness probe
- `/q/health` - All health checks

### Metrics

```properties
quarkus.micrometer.enabled=true
quarkus.micrometer.export.prometheus.enabled=true
```

**Endpoint:** `/q/metrics`

---

## 🛠️ Useful Dev UI Paths

- `/q/dev-ui` - Dev UI Dashboard
- `/q/swagger-ui` - Swagger UI
- `/q/health` - Health checks
- `/q/metrics` - Metrics
- `/q/openapi` - OpenAPI spec

---

## 📦 Essential Extensions

```bash
# Web
quarkus ext add rest rest-jackson

# Database
quarkus ext add jdbc-postgresql hibernate-orm-panache

# Validation
quarkus ext add hibernate-validator

# OpenAPI
quarkus ext add smallrye-openapi

# Security
quarkus ext add security-jwt

# Messaging
quarkus ext add smallrye-reactive-messaging-kafka

# Health & Metrics
quarkus ext add smallrye-health micrometer-registry-prometheus

# Testing
quarkus ext add rest-assured
```

---

<div align="center">

**Print this page and keep it handy while developing!**

[⬅️ Back to Docs](../README.md)

</div>
