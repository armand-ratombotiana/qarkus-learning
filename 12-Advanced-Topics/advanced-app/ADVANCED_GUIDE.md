# 🚀 Module 12: Advanced Topics - Implementation Guide

## 📋 Overview

This guide covers advanced Quarkus features including gRPC services, distributed tracing with OpenTelemetry, custom metrics, performance tuning, and GraphQL APIs.

**Duration:** 12+ hours
**Difficulty:** 🔴 Expert
**Prerequisites:** Modules 01-11 completed

---

## 🎯 What You'll Learn

- ✅ Build gRPC services with Protocol Buffers
- ✅ Implement distributed tracing with OpenTelemetry
- ✅ Create custom metrics and monitoring
- ✅ Optimize application performance
- ✅ Build GraphQL APIs
- ✅ Implement caching strategies

---

## 📦 Project Structure

```
advanced-app/
├── src/
│   ├── main/
│   │   ├── java/com/learning/
│   │   │   ├── graphql/          # GraphQL API
│   │   │   │   ├── Book.java
│   │   │   │   ├── BookService.java
│   │   │   │   └── BookGraphQL.java
│   │   │   ├── grpc/              # gRPC Service
│   │   │   │   ├── model/
│   │   │   │   │   └── Product.java
│   │   │   │   └── ProductGrpcService.java
│   │   │   └── observability/     # Tracing & Metrics
│   │   │       ├── TracingService.java
│   │   │       ├── CustomMetricsService.java
│   │   │       └── ObservabilityResource.java
│   │   ├── proto/
│   │   │   └── product.proto      # Protocol Buffer definitions
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/learning/
│           └── graphql/
│               └── BookGraphQLTest.java
├── pom.xml
└── ADVANCED_GUIDE.md
```

---

## 🔧 Part 1: gRPC Service Implementation

### Step 1: Protocol Buffer Definition

**Location:** `src/main/proto/product.proto`

The proto file defines the gRPC service interface:

```protobuf
service ProductService {
  rpc GetProduct (ProductRequest) returns (ProductResponse) {}
  rpc ListProducts (EmptyRequest) returns (ProductListResponse) {}
  rpc CreateProduct (CreateProductRequest) returns (ProductResponse) {}
  rpc UpdateProduct (UpdateProductRequest) returns (ProductResponse) {}
  rpc DeleteProduct (ProductRequest) returns (DeleteProductResponse) {}
  rpc SearchProducts (SearchRequest) returns (ProductListResponse) {}
  rpc StreamProducts (EmptyRequest) returns (stream ProductResponse) {}
}
```

**Key Features:**
- Unary RPCs (request-response)
- Server-side streaming (StreamProducts)
- Complete CRUD operations
- Search functionality

### Step 2: Service Implementation

**Location:** `src/main/java/com/learning/grpc/ProductGrpcService.java`

```java
@GrpcService
public class ProductGrpcService implements ProductService {
    @Override
    public Uni<ProductResponse> getProduct(ProductRequest request) {
        // Implementation
    }

    @Override
    public Multi<ProductResponse> streamProducts(EmptyRequest request) {
        // Server streaming implementation
    }
}
```

**Features Implemented:**
- ✅ In-memory product storage
- ✅ Sample data initialization
- ✅ Full CRUD operations
- ✅ Search with filtering
- ✅ Server-side streaming
- ✅ Error handling

### Step 3: Testing gRPC Service

**Start the application:**
```bash
./mvnw quarkus:dev
```

**Test with grpcurl:**
```bash
# List products
grpcurl -plaintext localhost:9000 product.ProductService/ListProducts

# Get specific product
grpcurl -plaintext -d '{"id": 1}' \
  localhost:9000 product.ProductService/GetProduct

# Create product
grpcurl -plaintext -d '{
  "name": "New Product",
  "description": "Test product",
  "price": 99.99,
  "quantity": 10,
  "category": "Test"
}' localhost:9000 product.ProductService/CreateProduct

# Stream products
grpcurl -plaintext localhost:9000 product.ProductService/StreamProducts
```

---

## 📊 Part 2: OpenTelemetry Distributed Tracing

### Step 1: Configuration

**In application.properties:**
```properties
quarkus.otel.enabled=true
quarkus.otel.exporter.otlp.endpoint=http://localhost:4317
quarkus.otel.service.name=advanced-app
quarkus.otel.traces.sampler=always_on
```

### Step 2: Tracing Service Implementation

**Location:** `src/main/java/com/learning/observability/TracingService.java`

**Features:**
- ✅ Parent and child spans
- ✅ Custom attributes
- ✅ Exception recording
- ✅ Event logging
- ✅ Multi-step operations

**Example Usage:**
```java
public Map<String, Object> processOrder(String orderId) {
    Span parentSpan = tracer.spanBuilder("processOrder")
            .setAttribute("order.id", orderId)
            .startSpan();

    try (Scope scope = parentSpan.makeCurrent()) {
        // Step 1: Validate order
        validateOrder(orderId);

        // Step 2: Check inventory
        checkInventory(orderId);

        // Step 3: Process payment
        processPayment(orderId);

        parentSpan.addEvent("Order processed successfully");
        return result;
    } finally {
        parentSpan.end();
    }
}
```

### Step 3: Setting Up Jaeger for Visualization

**Using Docker:**
```bash
docker run -d --name jaeger \
  -p 5775:5775/udp \
  -p 6831:6831/udp \
  -p 6832:6832/udp \
  -p 5778:5778 \
  -p 16686:16686 \
  -p 14268:14268 \
  -p 14250:14250 \
  -p 9411:9411 \
  jaegertracing/all-in-one:latest
```

**Access Jaeger UI:**
```
http://localhost:16686
```

### Step 4: Testing Traces

**Test order processing:**
```bash
curl -X POST http://localhost:8080/api/observability/trace/order/ORDER-123
```

**View in Jaeger:**
1. Open http://localhost:16686
2. Select service: `advanced-app`
3. Click "Find Traces"
4. View the complete trace with all spans

---

## 📈 Part 3: Custom Metrics

### Implementation

**Location:** `src/main/java/com/learning/observability/CustomMetricsService.java`

**Metrics Types:**

1. **Counters** - Monotonically increasing values
   ```java
   Counter ordersProcessed = Counter.builder("orders.processed.total")
       .description("Total orders processed")
       .register(registry);
   ```

2. **Gauges** - Current value at a point in time
   ```java
   Gauge.builder("operations.active", activeOperations, AtomicInteger::get)
       .register(registry);
   ```

3. **Timers** - Duration measurements
   ```java
   Timer operationTimer = Timer.builder("operations.duration")
       .register(registry);
   ```

### Viewing Metrics

**Prometheus format:**
```bash
curl http://localhost:8080/q/metrics
```

**Custom metrics summary:**
```bash
curl http://localhost:8080/api/observability/metrics
```

**Response:**
```json
{
  "ordersProcessed": 42.0,
  "ordersFailed": 3.0,
  "activeOperations": 0,
  "successRate": "93.33%",
  "operationMeanTime": 125.5
}
```

---

## ⚡ Part 4: Performance Tuning

### Configuration Optimizations

**Thread Pool Tuning:**
```properties
quarkus.thread-pool.core-threads=8
quarkus.thread-pool.max-threads=32
quarkus.thread-pool.queue-size=100
```

### Caching Strategy

**Implementation:**
```java
@ApplicationScoped
public class BookService {
    @CacheResult(cacheName = "books")
    public Uni<Book> findById(Long id) {
        return Book.findById(id);
    }

    @CacheInvalidate(cacheName = "books")
    public Uni<Void> update(Book book) {
        return book.persistOrUpdate().replaceWithVoid();
    }
}
```

**Configuration:**
```properties
quarkus.cache.caffeine."books".initial-capacity=10
quarkus.cache.caffeine."books".maximum-size=100
quarkus.cache.caffeine."books".expire-after-write=10M
```

### Native Image Build

```bash
# Build native executable
./mvnw package -Dnative -Dquarkus.native.container-build=true

# Run native image
./target/advanced-app-1.0.0-SNAPSHOT-runner
```

**Performance Comparison:**

| Metric | JVM Mode | Native Mode |
|--------|----------|-------------|
| Startup Time | ~2.5s | ~0.015s |
| Memory (RSS) | ~150 MB | ~15 MB |
| First Request | ~100ms | ~5ms |

---

## 🎨 Part 5: GraphQL API

### Existing Implementation

**Location:** `src/main/java/com/learning/graphql/`

**GraphQL Schema Auto-generated:**
```graphql
type Book {
  id: ID!
  title: String!
  author: String!
  isbn: String
  price: Float!
  pages: Int
  available: Boolean!
}

type Query {
  allBooks: [Book!]!
  book(id: ID!): Book
  booksByAuthor(author: String!): [Book!]!
  availableBooks: [Book!]!
  searchBooks(query: String!): [Book!]!
}

type Mutation {
  createBook(title: String!, author: String!, isbn: String, price: Float!, pages: Int): Book!
  updateBook(id: ID!, title: String, author: String, price: Float): Book!
  deleteBook(id: ID!): Boolean!
}
```

### Testing GraphQL

**GraphQL UI:**
```
http://localhost:8080/graphql-ui
```

**Query Examples:**
```graphql
# Get all books
query {
  allBooks {
    id
    title
    author
    price
  }
}

# Search books
query {
  searchBooks(query: "Java") {
    id
    title
    author
  }
}

# Create book
mutation {
  createBook(
    title: "Advanced Quarkus"
    author: "John Doe"
    isbn: "123-456"
    price: 49.99
    pages: 500
  ) {
    id
    title
  }
}
```

---

## 🧪 Testing

### Run All Tests

```bash
./mvnw clean test
```

### Test GraphQL API

```bash
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "{ allBooks { id title author } }"}'
```

### Test gRPC Service

```bash
# Install grpcurl
brew install grpcurl  # macOS
# or download from https://github.com/fullstorydev/grpcurl

# Test service
grpcurl -plaintext localhost:9000 list
grpcurl -plaintext localhost:9000 product.ProductService/ListProducts
```

### Test Observability

```bash
# Trigger traced operation
curl -X POST http://localhost:8080/api/observability/trace/order/TEST-001

# View metrics
curl http://localhost:8080/api/observability/metrics

# Check health
curl http://localhost:8080/api/observability/health
```

---

## 📊 Monitoring Setup

### Prometheus Configuration

**prometheus.yml:**
```yaml
scrape_configs:
  - job_name: 'quarkus-app'
    metrics_path: '/q/metrics'
    static_configs:
      - targets: ['localhost:8080']
```

### Grafana Dashboard

**Import Dashboard:**
1. Access Grafana: http://localhost:3000
2. Import dashboard ID: 4701 (JVM Micrometer)
3. Add data source: Prometheus
4. View metrics

---

## 🎯 Best Practices

### 1. gRPC Service Design
- ✅ Use streaming for large datasets
- ✅ Implement proper error handling
- ✅ Add metadata for tracing
- ✅ Version your proto files

### 2. Tracing
- ✅ Use meaningful span names
- ✅ Add relevant attributes
- ✅ Record exceptions
- ✅ Keep spans short-lived

### 3. Metrics
- ✅ Use appropriate metric types
- ✅ Add descriptive labels
- ✅ Monitor business metrics
- ✅ Set up alerting

### 4. Performance
- ✅ Profile before optimizing
- ✅ Use caching strategically
- ✅ Optimize database queries
- ✅ Consider native compilation

---

## 🚀 Production Checklist

- [ ] Configure OpenTelemetry collector
- [ ] Set up Prometheus scraping
- [ ] Create Grafana dashboards
- [ ] Configure alerting rules
- [ ] Enable access logging
- [ ] Set up log aggregation
- [ ] Implement circuit breakers
- [ ] Configure rate limiting
- [ ] Test failover scenarios
- [ ] Document runbooks

---

## 🐛 Troubleshooting

### gRPC Issues

**Problem:** gRPC service not starting
**Solution:** Check port 9000 is available
```bash
lsof -i :9000
```

### Tracing Issues

**Problem:** Traces not appearing in Jaeger
**Solution:** Verify OpenTelemetry configuration
```bash
curl http://localhost:8080/q/health
```

### Performance Issues

**Problem:** High memory usage
**Solution:** Tune JVM parameters
```bash
-Xmx512m -Xms512m -XX:+UseG1GC
```

---

## 📚 Additional Resources

- [Quarkus gRPC Guide](https://quarkus.io/guides/grpc)
- [OpenTelemetry Documentation](https://opentelemetry.io/docs/)
- [Micrometer Documentation](https://micrometer.io/docs)
- [GraphQL Specification](https://graphql.org/learn/)
- [Protocol Buffers Guide](https://protobuf.dev/)

---

## 🎉 Conclusion

You've successfully implemented:
- ✅ gRPC service with Protocol Buffers
- ✅ Distributed tracing with OpenTelemetry
- ✅ Custom metrics and monitoring
- ✅ Performance optimizations
- ✅ GraphQL API with caching
- ✅ Production-ready configurations

**Next Steps:**
1. Build a microservices system using these patterns
2. Deploy to Kubernetes with observability
3. Implement custom Quarkus extensions
4. Contribute to the Quarkus community

---

**Last Updated:** 2025-01-13
**Module:** 12 - Advanced Topics
**Status:** Complete ✅
