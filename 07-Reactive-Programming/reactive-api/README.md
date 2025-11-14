# Module 07: Reactive Programming with Mutiny

Complete implementation demonstrating reactive programming using Mutiny's `Uni` and `Multi` types with Hibernate Reactive.

## 🎯 Learning Objectives

- Understand reactive programming principles
- Use Mutiny `Uni` for single-value async operations
- Use Mutiny `Multi` for streaming operations
- Implement reactive database access with Hibernate Reactive
- Handle errors reactively
- Combine and transform reactive streams
- Use Server-Sent Events (SSE)

## 📦 What is Reactive Programming?

**Reactive Programming** is a paradigm for handling asynchronous data streams and events. Instead of blocking threads waiting for results, reactive code is non-blocking and event-driven.

### Mutiny Types

| Type | Description | Example |
|------|-------------|---------|
| `Uni<T>` | Represents 0 or 1 item | Database query result |
| `Multi<T>` | Represents 0 to N items | Stream of events |

### Benefits

✅ **Non-blocking** - Efficient resource utilization
✅ **Scalable** - Handle more concurrent requests
✅ **Back-pressure** - Control flow of data
✅ **Composable** - Chain operations elegantly

## 📦 Project Structure

```
reactive-api/
├── src/main/java/com/learning/
│   ├── entity/
│   │   └── Task.java                     # Reactive Panache entity
│   └── resource/
│       ├── TaskResource.java             # Reactive CRUD API
│       └── ReactiveExamplesResource.java # Uni/Multi examples
└── src/test/java/com/learning/
    ├── TaskResourceTest.java             # 13 tests
    └── ReactiveExamplesTest.java         # 15 tests
```

## 🚀 Quick Start

```bash
cd 07-Reactive-Programming/reactive-api

# Start with DevServices (auto-starts PostgreSQL)
./mvnw quarkus:dev

# Run tests
./mvnw test
```

## 📚 Key Concepts

### 1. Uni - Single Async Value

```java
// Create Uni
Uni<String> uni = Uni.createFrom().item("Hello");

// Transform
Uni<String> transformed = uni
    .onItem().transform(String::toUpperCase);

// Async operation
Uni<Task> task = Task.findByIdAsync(1L);
```

### 2. Multi - Multiple Values Stream

```java
// Create Multi
Multi<Integer> multi = Multi.createFrom().range(1, 11);

// Transform
Multi<Integer> squares = multi
    .onItem().transform(n -> n * n);

// Filter
Multi<Integer> evens = multi
    .select().where(n -> n % 2 == 0);
```

### 3. Reactive Entity

```java
@Entity
public class Task extends PanacheEntity {
    public String title;
    public Boolean completed;

    // Returns Uni<Task>
    public static Uni<Task> findByIdAsync(Long id) {
        return findById(id);
    }

    // Returns Uni<List<Task>>
    public static Uni<List<Task>> findAllAsync() {
        return listAll();
    }
}
```

### 4. Reactive REST Endpoint

```java
@Path("/api/tasks")
public class TaskResource {

    @GET
    public Uni<List<Task>> getAllTasks() {
        return Task.findAllAsync();
    }

    @GET
    @Path("/{id}")
    public Uni<Response> getTaskById(@PathParam("id") Long id) {
        return Task.findByIdAsync(id)
            .onItem().transform(task -> {
                if (task == null) {
                    return Response.status(404).build();
                }
                return Response.ok(task).build();
            });
    }

    @POST
    public Uni<Response> createTask(Task task) {
        return Panache.withTransaction(task::persist)
            .replaceWith(task)
            .onItem().transform(created ->
                Response.status(201).entity(created).build()
            );
    }
}
```

### 5. Transformations

```java
// Chain transformations
Uni<String> result = Uni.createFrom().item("hello")
    .onItem().transform(String::toUpperCase)  // "HELLO"
    .onItem().transform(s -> s + " WORLD");   // "HELLO WORLD"

// Transform Multi
Multi<String> fruits = Multi.createFrom().items("apple", "banana")
    .onItem().transform(String::toUpperCase)
    .onItem().transform(s -> "Fruit: " + s);
```

### 6. Error Handling

```java
// Recover from failure
Uni<String> safe = Uni.createFrom()
    .failure(new RuntimeException("Error"))
    .onFailure().recoverWithItem("Fallback value");

// Retry on failure
Uni<String> retry = Uni.createFrom().item(() -> callExternalService())
    .onFailure().retry().atMost(3);

// Retry with backoff
Uni<String> backoff = Uni.createFrom().item(() -> callExternalService())
    .onFailure().retry()
    .withBackOff(Duration.ofMillis(100))
    .atMost(5);
```

### 7. Combining

```java
// Combine multiple Unis
Uni<String> combined = Uni.combine().all()
    .unis(uni1, uni2, uni3)
    .combinedWith((r1, r2, r3) ->
        r1 + ", " + r2 + ", " + r3
    );

// Merge Multis
Multi<Integer> merged = Multi.createBy()
    .merging().streams(multi1, multi2);

// Concatenate Multis
Multi<Integer> concat = Multi.createBy()
    .concatenating().streams(multi1, multi2);
```

### 8. Server-Sent Events (SSE)

```java
@GET
@Path("/stream")
@Produces(MediaType.SERVER_SENT_EVENTS)
public Multi<String> streamEvents() {
    return Multi.createFrom().ticks()
        .every(Duration.ofSeconds(1))
        .onItem().transform(tick -> "Event " + tick)
        .select().first(10);
}
```

## 🧪 API Examples

### Task API

**Get all tasks:**
```bash
curl http://localhost:8080/api/tasks
```

**Create task:**
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Learn Mutiny",
    "description": "Master reactive programming",
    "completed": false,
    "priority": "HIGH"
  }'
```

**Complete task:**
```bash
curl -X PATCH http://localhost:8080/api/tasks/1/complete
```

### Reactive Examples

**Simple Uni:**
```bash
curl http://localhost:8080/api/reactive/uni/simple
# "Hello from Uni!"
```

**Transform:**
```bash
curl "http://localhost:8080/api/reactive/uni/transform?name=Quarkus"
# "HELLO, QUARKUS!"
```

**Simple Multi:**
```bash
curl http://localhost:8080/api/reactive/multi/simple
# [1, 2, 3, 4, 5]
```

**Filter Multi:**
```bash
curl http://localhost:8080/api/reactive/multi/filter
# [2, 4, 6, 8, 10, 12, 14, 16, 18, 20]
```

**Stream (SSE):**
```bash
curl http://localhost:8080/api/reactive/multi/stream
# data: Event 0
# data: Event 1
# data: Event 2
# ...
```

**Parallel execution:**
```bash
curl http://localhost:8080/api/reactive/timing/parallel
# "Completed: Task 1, Task 2, Task 3"
```

## 🧪 Test Coverage

**28 comprehensive tests**:

### TaskResourceTest (13 tests)
- ✅ Get all tasks
- ✅ Get task by ID
- ✅ Get completed/pending tasks
- ✅ Filter by priority
- ✅ Search tasks
- ✅ Count tasks
- ✅ Create/Update/Delete tasks

### ReactiveExamplesTest (15 tests)
- ✅ Simple Uni operations
- ✅ Transform operations
- ✅ Error handling
- ✅ Multi operations
- ✅ Combining streams
- ✅ Timing and delays

## 🔍 Reactive vs Imperative

### Imperative (Blocking)
```java
@GET
public List<Task> getTasks() {
    return Task.listAll(); // Blocks thread
}
```

### Reactive (Non-blocking)
```java
@GET
public Uni<List<Task>> getTasks() {
    return Task.findAllAsync(); // Non-blocking
}
```

## 🎓 When to Use Reactive?

✅ **High concurrency** - Many simultaneous requests
✅ **I/O bound** - Database, REST calls, file operations
✅ **Streaming** - Real-time data, events, SSE
✅ **Microservices** - Async communication

❌ **CPU intensive** - Heavy computations
❌ **Simple CRUD** - Basic operations (imperative is fine)
❌ **Legacy integration** - Blocking libraries

## 📖 Learning Path

1. **Understand Uni vs Multi**
2. **Try ReactiveExamplesResource** - See patterns
3. **Study TaskResource** - Real-world usage
4. **Run tests** - See reactive testing
5. **Try SSE endpoint** - Experience streaming

## 🎓 Quiz

1. What's the difference between `Uni` and `Multi`?
2. How do you transform a `Uni<String>` to uppercase?
3. How do you handle errors in reactive code?
4. When should you use reactive programming?
5. How do you combine multiple `Uni` results?

## 🚀 Next Steps

- **Module 08**: Reactive Kafka messaging
- **Module 09**: Reactive security
- **Module 10**: Testing reactive code

## 📚 References

- [Mutiny Guide](https://smallrye.io/smallrye-mutiny/)
- [Quarkus Reactive Guide](https://quarkus.io/guides/getting-started-reactive)
- [Hibernate Reactive](https://quarkus.io/guides/hibernate-reactive-panache)

---

**Module Status**: ✅ Complete - 28 tests, Mutiny Uni/Multi demonstrated

**Key Takeaway**: Reactive programming with Mutiny provides elegant, non-blocking APIs that scale better under high load by efficiently utilizing system resources.
