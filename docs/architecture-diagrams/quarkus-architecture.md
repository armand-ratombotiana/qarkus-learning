# 🏗️ Quarkus Architecture Diagrams

## Overall Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                     QUARKUS APPLICATION                         │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌───────────────────────────────────────────────────────────┐ │
│  │              APPLICATION CODE                             │ │
│  │  (REST Resources, Services, Repositories)                 │ │
│  └───────────────┬───────────────────────────────────────────┘ │
│                  │                                              │
│  ┌───────────────▼───────────────────────────────────────────┐ │
│  │           JAVA STANDARDS LAYER                            │ │
│  │  JAX-RS │ CDI │ JPA │ JSON-B │ Bean Validation │ MP APIs  │ │
│  └───────────────┬───────────────────────────────────────────┘ │
│                  │                                              │
│  ┌───────────────▼───────────────────────────────────────────┐ │
│  │          QUARKUS EXTENSIONS                               │ │
│  │  RESTEasy │ Arc │ Hibernate │ Kafka │ Security │ ...      │ │
│  └───────────────┬───────────────────────────────────────────┘ │
│                  │                                              │
│  ┌───────────────▼───────────────────────────────────────────┐ │
│  │               QUARKUS CORE                                │ │
│  │  • Build Time Augmentation                                │ │
│  │  • Configuration                                          │ │
│  │  • Dependency Injection (Arc)                             │ │
│  │  • Lifecycle Management                                   │ │
│  └───────────────┬───────────────────────────────────────────┘ │
│                  │                                              │
└──────────────────┼──────────────────────────────────────────────┘
                   │
        ┌──────────▼───────────┐
        │   Runtime Platform   │
        ├──────────────────────┤
        │  JVM (HotSpot)  or   │
        │  GraalVM Native      │
        └──────────────────────┘
```

---

## Build Time vs Runtime Processing

```
┌────────────────────────────────────────────────────────────────┐
│                    BUILD TIME (Maven/Gradle)                   │
├────────────────────────────────────────────────────────────────┤
│                                                                │
│  1. Classpath Scanning       ────────────┐                    │
│  2. Annotation Processing                │                    │
│  3. Metadata Collection                  │  Quarkus           │
│  4. Dead Code Elimination                │  Build Step        │
│  5. Bytecode Transformation              │  Processors        │
│  6. Proxy Generation                     │                    │
│  7. Configuration Resolution ────────────┘                    │
│                                                                │
│                          ↓                                     │
│                                                                │
│              Pre-processed Bytecode                            │
│              + Static Initialization                           │
│                                                                │
└────────────────────────┬───────────────────────────────────────┘
                         │
                         ↓
┌────────────────────────────────────────────────────────────────┐
│                       RUNTIME (JVM/Native)                     │
├────────────────────────────────────────────────────────────────┤
│                                                                │
│  1. Load pre-processed code                                   │
│  2. Initialize CDI container (already augmented)              │
│  3. Start HTTP server                                         │
│  4. Application ready                                         │
│                                                                │
│  ⚡ FAST STARTUP: Most work already done at build time!       │
│                                                                │
└────────────────────────────────────────────────────────────────┘
```

### Traditional Framework

```
BUILD TIME                  RUNTIME
─────────                   ─────────
Compile Java    ────────→   Classpath Scanning    ←─┐
Generate .class             Annotation Processing   │
Package JAR                 Metadata Collection     │ SLOW
                           Bean Proxies Generation  │ STARTUP
                           Framework Initialization │
                           Application Ready       ─┘
```

### Quarkus Framework

```
BUILD TIME                            RUNTIME
─────────                             ─────────
Compile Java                          Load bytecode     ←─┐
Classpath Scanning                    Initialize beans    │ FAST
Annotation Processing                 Start HTTP server   │ STARTUP
Metadata Collection                   Application Ready ─┘
Bean Proxies Generation
Framework Initialization
Package optimized JAR/Native
```

---

## Request Processing Flow

```
┌──────────────────────────────────────────────────────────────┐
│  1. HTTP REQUEST                                             │
│     GET /api/users/1                                         │
└────────────────┬─────────────────────────────────────────────┘
                 │
                 ↓
┌────────────────────────────────────────────────────────────────┐
│  2. QUARKUS HTTP ENGINE (Vert.x)                               │
│     • Parse HTTP request                                       │
│     • Extract headers, body, parameters                        │
└────────────────┬───────────────────────────────────────────────┘
                 │
                 ↓
┌────────────────────────────────────────────────────────────────┐
│  3. JAX-RS ROUTING (RESTEasy)                                  │
│     • Match URL pattern: /api/users/{id}                       │
│     • Identify resource class: UserResource                    │
│     • Find method: getUserById(Long id)                        │
└────────────────┬───────────────────────────────────────────────┘
                 │
                 ↓
┌────────────────────────────────────────────────────────────────┐
│  4. PARAMETER CONVERSION                                       │
│     • Path param "1" → Long 1                                  │
│     • Query params, headers extraction                         │
└────────────────┬───────────────────────────────────────────────┘
                 │
                 ↓
┌────────────────────────────────────────────────────────────────┐
│  5. CDI INJECTION (Arc)                                        │
│     • Resolve @Inject UserService                              │
│     • Inject into UserResource                                 │
└────────────────┬───────────────────────────────────────────────┘
                 │
                 ↓
┌────────────────────────────────────────────────────────────────┐
│  6. METHOD INVOCATION                                          │
│     UserResource.getUserById(1L)                               │
│       ↓                                                        │
│     UserService.findById(1L)                                   │
│       ↓                                                        │
│     Database query                                             │
└────────────────┬───────────────────────────────────────────────┘
                 │
                 ↓
┌────────────────────────────────────────────────────────────────┐
│  7. RESPONSE MARSHALLING                                       │
│     • Convert User object to JSON                              │
│     • Set Content-Type: application/json                       │
│     • Set HTTP status: 200 OK                                  │
└────────────────┬───────────────────────────────────────────────┘
                 │
                 ↓
┌────────────────────────────────────────────────────────────────┐
│  8. HTTP RESPONSE                                              │
│     200 OK                                                     │
│     {"id":1,"name":"Alice","email":"alice@example.com"}       │
└────────────────────────────────────────────────────────────────┘
```

---

## CDI Bean Lifecycle

```
┌─────────────────────────────────────────────────────────────┐
│                  APPLICATION STARTUP                        │
└─────────────────┬───────────────────────────────────────────┘
                  │
                  ↓
┌─────────────────────────────────────────────────────────────┐
│  1. CDI CONTAINER INITIALIZATION (Arc)                      │
│     • Load bean definitions (created at build time)         │
│     • Prepare bean instances                                │
└─────────────────┬───────────────────────────────────────────┘
                  │
                  ↓
┌─────────────────────────────────────────────────────────────┐
│  2. BEAN CREATION                                           │
│                                                             │
│  @ApplicationScoped  ──→  Created once, shared             │
│  @Singleton          ──→  Eagerly initialized              │
│  @RequestScoped      ──→  Created per HTTP request         │
│  @Dependent          ──→  Created per injection point      │
│                                                             │
└─────────────────┬───────────────────────────────────────────┘
                  │
                  ↓
┌─────────────────────────────────────────────────────────────┐
│  3. DEPENDENCY INJECTION                                    │
│                                                             │
│     @Inject                                                 │
│     UserService userService;                                │
│            ↓                                                │
│     Arc resolves and injects UserService instance           │
│                                                             │
└─────────────────┬───────────────────────────────────────────┘
                  │
                  ↓
┌─────────────────────────────────────────────────────────────┐
│  4. POST-CONSTRUCT (@PostConstruct)                         │
│                                                             │
│     @PostConstruct                                          │
│     void init() {                                           │
│         // Initialization logic                             │
│     }                                                       │
│                                                             │
└─────────────────┬───────────────────────────────────────────┘
                  │
                  ↓
┌─────────────────────────────────────────────────────────────┐
│  5. BEAN READY FOR USE                                      │
└─────────────────────────────────────────────────────────────┘
                  │
                  │ (Application running)
                  │
                  ↓
┌─────────────────────────────────────────────────────────────┐
│  6. PRE-DESTROY (@PreDestroy)                               │
│                                                             │
│     @PreDestroy                                             │
│     void cleanup() {                                        │
│         // Cleanup logic                                    │
│     }                                                       │
│                                                             │
└─────────────────┬───────────────────────────────────────────┘
                  │
                  ↓
┌─────────────────────────────────────────────────────────────┐
│              APPLICATION SHUTDOWN                           │
└─────────────────────────────────────────────────────────────┘
```

---

## Native Image Compilation Flow

```
┌────────────────────────────────────────────────────────────┐
│  1. SOURCE CODE                                            │
│     .java files + resources                                │
└────────────────┬───────────────────────────────────────────┘
                 │
                 ↓
┌────────────────────────────────────────────────────────────┐
│  2. JAVA COMPILATION                                       │
│     javac → .class files                                   │
└────────────────┬───────────────────────────────────────────┘
                 │
                 ↓
┌────────────────────────────────────────────────────────────┐
│  3. QUARKUS BUILD STEPS                                    │
│     • Extension processors                                 │
│     • Bytecode transformation                              │
│     • Generate reflection config                           │
│     • Generate resource config                             │
└────────────────┬───────────────────────────────────────────┘
                 │
                 ↓
┌────────────────────────────────────────────────────────────┐
│  4. GRAALVM NATIVE IMAGE                                   │
│     • Reachability analysis                                │
│     • Ahead-of-time compilation                            │
│     • Dead code elimination                                │
│     • Heap snapshotting                                    │
└────────────────┬───────────────────────────────────────────┘
                 │
                 ↓
┌────────────────────────────────────────────────────────────┐
│  5. NATIVE EXECUTABLE                                      │
│     • Platform-specific binary                             │
│     • No JVM required                                      │
│     • Ultra-fast startup (~0.016s)                         │
│     • Minimal memory footprint (~13MB)                     │
└────────────────────────────────────────────────────────────┘
```

---

## Microservices Architecture with Quarkus

```
┌─────────────────────────────────────────────────────────────┐
│                      API GATEWAY                            │
│                   (Quarkus REST Client)                     │
└──────┬──────────────────┬──────────────────┬───────────────┘
       │                  │                  │
       ↓                  ↓                  ↓
┌─────────────┐   ┌─────────────┐   ┌─────────────┐
│   User      │   │   Product   │   │   Order     │
│   Service   │   │   Service   │   │   Service   │
├─────────────┤   ├─────────────┤   ├─────────────┤
│ Quarkus     │   │ Quarkus     │   │ Quarkus     │
│ REST        │   │ REST        │   │ REST        │
│ Panache     │   │ Panache     │   │ Panache     │
└──────┬──────┘   └──────┬──────┘   └──────┬──────┘
       │                  │                  │
       ↓                  ↓                  ↓
┌─────────────┐   ┌─────────────┐   ┌─────────────┐
│  PostgreSQL │   │  PostgreSQL │   │  PostgreSQL │
│  Database   │   │  Database   │   │  Database   │
└─────────────┘   └─────────────┘   └─────────────┘

       ┌──────────────────────────────┐
       │   Kafka Event Bus            │
       │  (Reactive Messaging)        │
       └──────────────────────────────┘
```

---

## Reactive Architecture

```
┌────────────────────────────────────────────────────────────┐
│                   HTTP REQUEST                             │
└────────────────┬───────────────────────────────────────────┘
                 │
                 ↓
┌────────────────────────────────────────────────────────────┐
│  REST Resource (Reactive)                                  │
│                                                            │
│  @GET                                                      │
│  public Uni<User> getUser(@PathParam("id") Long id) {     │
│      return userService.findById(id);  ←── Returns Uni    │
│  }                                                         │
└────────────────┬───────────────────────────────────────────┘
                 │ Non-blocking
                 ↓
┌────────────────────────────────────────────────────────────┐
│  Service Layer (Reactive)                                  │
│                                                            │
│  public Uni<User> findById(Long id) {                     │
│      return User.findById(id)  ←── Hibernate Reactive     │
│  }                                                         │
└────────────────┬───────────────────────────────────────────┘
                 │ Non-blocking
                 ↓
┌────────────────────────────────────────────────────────────┐
│  Database (Reactive Driver)                                │
│  • PostgreSQL reactive                                     │
│  • Non-blocking I/O                                        │
└────────────────┬───────────────────────────────────────────┘
                 │
                 ↓
┌────────────────────────────────────────────────────────────┐
│           Response (Uni<User>)                             │
│  Completes asynchronously without blocking threads         │
└────────────────────────────────────────────────────────────┘
```

**Benefits:**
- No thread blocking
- Higher throughput
- Better resource utilization
- Scales to handle more concurrent requests

---

<div align="center">

[⬅️ Back to Docs](../README.md)

</div>
