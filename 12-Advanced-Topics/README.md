# 🚀 Module 12: Advanced Quarkus Topics

> **Master advanced patterns and production optimizations**

## 📋 Module Overview

**Duration:** 10+ hours
**Difficulty:** 🔴 Advanced
**Prerequisites:** Modules 01-11 completed

### What You'll Learn
- ✅ Custom Quarkus extensions
- ✅ Multi-module applications
- ✅ Performance tuning
- ✅ Observability (metrics, tracing)
- ✅ GraphQL APIs
- ✅ gRPC services
- ✅ Production best practices

---

## 🔧 Custom Extensions

### Creating an Extension

```bash
# Create extension scaffold
mvn io.quarkus:quarkus-maven-plugin:create-extension \
  -DextensionId=my-extension \
  -DgroupId=com.example \
  -DartifactId=my-extension
```

**Extension Structure:**
```
my-extension/
├── deployment/          # Build-time processing
│   └── processor/
└── runtime/            # Runtime components
    └── config/
```

**Build Step Processor:**
```java
@BuildStep
FeatureBuildItem feature() {
    return new FeatureBuildItem("my-extension");
}

@BuildStep
@Record(ExecutionTime.RUNTIME_INIT)
void setupService(
    MyExtensionRecorder recorder,
    BuildProducer<SyntheticBeanBuildItem> syntheticBeans
) {
    syntheticBeans.produce(
        SyntheticBeanBuildItem
            .configure(MyService.class)
            .supplier(recorder.createMyService())
            .done()
    );
}
```

---

## 📦 Multi-Module Projects

**Structure:**
```
my-app/
├── my-app-domain/         # Shared models
├── my-app-api/           # REST API
├── my-app-processor/     # Kafka consumer
└── my-app-common/        # Utilities
```

**Parent pom.xml:**
```xml
<modules>
    <module>my-app-domain</module>
    <module>my-app-common</module>
    <module>my-app-api</module>
    <module>my-app-processor</module>
</modules>
```

---

## ⚡ Performance Tuning

### 1. Startup Optimization

**application.properties:**
```properties
# Reduce startup time
quarkus.package.type=fast-jar
quarkus.datasource.jdbc.pooling-enabled=true
quarkus.datasource.jdbc.min-size=1
quarkus.datasource.jdbc.max-size=10

# Native image optimizations
quarkus.native.additional-build-args=-march=native,--initialize-at-build-time
```

### 2. Memory Optimization

```properties
# JVM memory settings
quarkus.native.native-image-xmx=8g

# Native image
-Xmx128m -Xms128m
```

### 3. Caching

```java
@ApplicationScoped
public class ProductService {

    @CacheResult(cacheName = "products")
    public Uni<Product> findById(Long id) {
        return Product.findById(id);
    }

    @CacheInvalidate(cacheName = "products")
    public Uni<Void> update(Product product) {
        return product.persistOrUpdate()
            .replaceWithVoid();
    }
}
```

---

## 📊 Observability

### 1. Distributed Tracing

**Add Extension:**
```bash
quarkus ext add opentelemetry
```

**Configuration:**
```properties
quarkus.opentelemetry.enabled=true
quarkus.opentelemetry.tracer.exporter.otlp.endpoint=http://jaeger:4317
```

**Custom Spans:**
```java
@Inject
Tracer tracer;

public Uni<Order> processOrder(Order order) {
    Span span = tracer.spanBuilder("processOrder")
        .setAttribute("order.id", order.id)
        .startSpan();

    return order.persist()
        .invoke(() -> span.end());
}
```

### 2. Custom Metrics

```java
@ApplicationScoped
public class OrderMetrics {

    private final Counter orderCounter;
    private final Timer orderTimer;

    public OrderMetrics(MeterRegistry registry) {
        this.orderCounter = registry.counter("orders.created");
        this.orderTimer = registry.timer("orders.processing.time");
    }

    public void recordOrder() {
        orderCounter.increment();
    }

    public void recordProcessingTime(Duration duration) {
        orderTimer.record(duration);
    }
}
```

---

## 🎨 GraphQL

**Add Extension:**
```bash
quarkus ext add smallrye-graphql
```

**GraphQL API:**
```java
@GraphQLApi
public class ProductGraphQL {

    @Query
    public List<Product> products() {
        return Product.listAll();
    }

    @Query
    public Product product(@Name("id") Long id) {
        return Product.findById(id);
    }

    @Mutation
    public Product createProduct(
        @Name("name") String name,
        @Name("price") BigDecimal price
    ) {
        Product product = new Product();
        product.name = name;
        product.price = price;
        product.persist();
        return product;
    }
}
```

**Test:**
```graphql
query {
  products {
    id
    name
    price
  }
}

mutation {
  createProduct(name: "New Product", price: 99.99) {
    id
    name
  }
}
```

---

## 🌐 gRPC Services

**Add Extension:**
```bash
quarkus ext add grpc
```

**Protocol Buffer:**
```protobuf
syntax = "proto3";

option java_package = "com.example.grpc";

service GreetingService {
  rpc SayHello (HelloRequest) returns (HelloReply) {}
}

message HelloRequest {
  string name = 1;
}

message HelloReply {
  string message = 1;
}
```

**Service Implementation:**
```java
@GrpcService
public class GreetingService implements Greeting {

    @Override
    public Uni<HelloReply> sayHello(HelloRequest request) {
        return Uni.createFrom().item(
            HelloReply.newBuilder()
                .setMessage("Hello " + request.getName())
                .build()
        );
    }
}
```

---

## 🎯 Production Checklist

### Security
- [ ] Enable HTTPS/TLS
- [ ] Configure CORS properly
- [ ] Use secrets management
- [ ] Implement rate limiting
- [ ] Enable security headers

### Performance
- [ ] Enable native image
- [ ] Configure connection pooling
- [ ] Implement caching
- [ ] Optimize database queries
- [ ] Use CDN for static assets

### Monitoring
- [ ] Configure health checks
- [ ] Enable metrics collection
- [ ] Set up distributed tracing
- [ ] Configure log aggregation
- [ ] Set up alerting

### Reliability
- [ ] Implement circuit breakers
- [ ] Configure retries
- [ ] Set up backups
- [ ] Test disaster recovery
- [ ] Document runbooks

---

## 🎓 Final Project: Microservices System

Build a complete e-commerce system with:

1. **API Gateway** (Quarkus + REST)
2. **Product Service** (Native, Panache)
3. **Order Service** (Reactive, Kafka)
4. **Payment Service** (gRPC)
5. **Notification Service** (Kafka consumer)
6. **Analytics Service** (Kafka Streams)

**Requirements:**
- Kubernetes deployment
- Native compilation
- Distributed tracing
- Metrics & monitoring
- Security with JWT
- CI/CD pipeline

---

## 🎯 Key Takeaways

✅ **Custom extensions** extend Quarkus capabilities
✅ **Multi-module** projects organize large codebases
✅ **Performance tuning** optimizes resources
✅ **Observability** enables monitoring
✅ **GraphQL & gRPC** provide alternative APIs
✅ **Production readiness** requires comprehensive testing

---

## 🎉 Congratulations!

You've completed the Quarkus Learning Journey! You now have the skills to:

- Build production-ready Quarkus applications
- Deploy to cloud platforms
- Implement reactive patterns
- Secure applications properly
- Monitor and troubleshoot issues

### Next Steps:
1. Build your own projects
2. Contribute to Quarkus
3. Join the community
4. Share your knowledge

---

<div align="center">

**You're now a Quarkus expert! 🚀**

[⬅️ Previous Module](../11-Quarkus-Cloud-Native) | [Back to Main](../README.md)

**Star the repo** | **Share your success** | **Keep learning!**

</div>
