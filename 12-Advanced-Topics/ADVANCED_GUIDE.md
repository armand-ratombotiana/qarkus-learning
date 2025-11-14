# 🚀 Advanced Quarkus Topics Guide

## Module 12: Advanced Implementation

This guide covers the practical implementation of advanced Quarkus features including GraphQL, caching, and metrics.

---

## Quick Start

### 1. Build and Run

```bash
cd 12-Advanced-Topics/advanced-app

# Build
./mvnw clean package

# Run
java -jar target/quarkus-app/quarkus-run.jar

# Test
curl http://localhost:8080/q/health
```

### 2. Access GraphQL

**GraphQL Playground:**
```
http://localhost:8080/graphql-ui/
```

**GraphQL Endpoint:**
```
POST http://localhost:8080/graphql
```

---

## GraphQL Examples

### Query: Get All Books

```graphql
query {
  allBooks {
    id
    title
    author
    price
    pages
  }
}
```

### Query: Get Book by ID

```graphql
query {
  book(id: 1) {
    id
    title
    author
    isbn
    price
  }
}
```

### Query: Get Books by Author

```graphql
query {
  booksByAuthor(author: "Joshua Bloch") {
    id
    title
    author
    price
  }
}
```

### Query: Get Available Books

```graphql
query {
  availableBooks {
    id
    title
    author
    available
  }
}
```

### Query: Search Books

```graphql
query {
  searchBooks(query: "Java") {
    id
    title
    author
    price
  }
}
```

### Mutation: Create Book

```graphql
mutation {
  createBook(
    title: "New Book"
    author: "Test Author"
    isbn: "978-0123456789"
    price: 29.99
    pages: 300
  ) {
    id
    title
    author
    price
  }
}
```

### Mutation: Update Book

```graphql
mutation {
  updateBook(
    id: 1
    title: "Updated Title"
    author: "Updated Author"
    price: 49.99
  ) {
    id
    title
    author
    price
  }
}
```

### Mutation: Delete Book

```graphql
mutation {
  deleteBook(id: 1)
}
```

---

## Caching

### How It Works

The `BookService` uses Quarkus caching with Caffeine:

```java
@CacheResult(cacheName = "books")
public Book getBookById(Long id) {
    // This result is cached
    return books.get(id);
}

@CacheInvalidate(cacheName = "books")
public Book updateBook(Long id, Book book) {
    // Cache is invalidated on update
    return bookService.updateBook(id, book);
}
```

### Configuration

```properties
# Cache configuration
quarkus.cache.type=caffeine
quarkus.cache.caffeine.initial-capacity=100
quarkus.cache.caffeine.maximum-size=1000
quarkus.cache.caffeine.expire-after-write=5m
```

### Benefits

- **Reduced Database Calls:** Frequently accessed data is cached
- **Improved Performance:** Cache hits are much faster than database queries
- **Automatic Invalidation:** Cache is automatically cleared on updates
- **Configurable TTL:** Cache entries expire after configured time

---

## Metrics

### Available Metrics

```bash
# Get all metrics
curl http://localhost:8080/q/metrics

# Filter GraphQL metrics
curl http://localhost:8080/q/metrics | grep graphql_

# Filter JVM metrics
curl http://localhost:8080/q/metrics | grep jvm_
```

### Custom Metrics

The GraphQL API tracks:
- `graphql.query.allBooks` - Number of allBooks queries
- `graphql.query.book` - Number of book queries
- `graphql.query.booksByAuthor` - Number of booksByAuthor queries
- `graphql.mutation.createBook` - Number of createBook mutations
- `graphql.mutation.updateBook` - Number of updateBook mutations
- `graphql.mutation.deleteBook` - Number of deleteBook mutations

### Prometheus Integration

```bash
# Prometheus metrics endpoint
curl http://localhost:8080/q/metrics

# Format: Prometheus text format
# Example output:
# graphql_query_allBooks_total 5.0
# graphql_mutation_createBook_total 2.0
```

---

## Testing

### Run Tests

```bash
./mvnw test
```

### Test Coverage

- 9 GraphQL integration tests
- Query tests (allBooks, book, booksByAuthor, availableBooks, searchBooks)
- Mutation tests (createBook, updateBook, deleteBook)
- Schema validation test

---

## Performance Tuning

### 1. Enable Caching

```properties
quarkus.cache.type=caffeine
quarkus.cache.caffeine.maximum-size=1000
```

### 2. Optimize GraphQL

```properties
# GraphQL configuration
quarkus.smallrye-graphql.root-path=/graphql
quarkus.smallrye-graphql.enable-metrics=true
```

### 3. Connection Pooling

```properties
quarkus.datasource.jdbc.pooling-enabled=true
quarkus.datasource.jdbc.min-size=5
quarkus.datasource.jdbc.max-size=20
```

### 4. Native Image

```bash
# Build native image
./mvnw package -Dnative

# Run native image
./target/advanced-app-1.0.0-runner
```

---

## Production Checklist

### Security
- [ ] Enable HTTPS/TLS
- [ ] Validate GraphQL queries
- [ ] Implement rate limiting
- [ ] Use authentication/authorization

### Performance
- [ ] Enable caching
- [ ] Configure connection pooling
- [ ] Use native image
- [ ] Monitor metrics

### Monitoring
- [ ] Enable health checks
- [ ] Configure metrics collection
- [ ] Set up log aggregation
- [ ] Configure alerting

### Reliability
- [ ] Implement error handling
- [ ] Configure retries
- [ ] Set up backups
- [ ] Test disaster recovery

---

## Advanced Features

### 1. Custom Caching Strategy

```java
@CacheResult(cacheName = "books", lockTimeout = 1000)
public Book getBookById(Long id) {
    // Cached with lock timeout
    return books.get(id);
}
```

### 2. Conditional Caching

```java
public Book getBook(Long id) {
    Book book = bookService.getBookById(id);
    if (book != null && book.getAvailable()) {
        // Cache only available books
        return book;
    }
    return book;
}
```

### 3. Custom Metrics

```java
@Inject
MeterRegistry meterRegistry;

public void recordMetric(String name, double value) {
    meterRegistry.gauge(name, value);
}
```

---

## Troubleshooting

### GraphQL Not Working

1. Check endpoint: `http://localhost:8080/graphql`
2. Verify GraphQL extension is installed
3. Check application logs for errors

### Cache Not Working

1. Verify cache configuration in `application.properties`
2. Check `@CacheResult` and `@CacheInvalidate` annotations
3. Monitor cache hits/misses in metrics

### Metrics Not Showing

1. Verify metrics endpoint: `http://localhost:8080/q/metrics`
2. Check Prometheus configuration
3. Ensure `quarkus-micrometer-registry-prometheus` is installed

---

## Commands Reference

```bash
# Build
./mvnw clean package
./mvnw clean package -Dnative

# Run
java -jar target/quarkus-app/quarkus-run.jar
./target/advanced-app-1.0.0-runner

# Test
./mvnw test
./mvnw test -Dtest=BookGraphQLTest

# GraphQL
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "{ allBooks { id title } }"}'

# Metrics
curl http://localhost:8080/q/metrics
curl http://localhost:8080/q/metrics | grep graphql_

# Health
curl http://localhost:8080/q/health
curl http://localhost:8080/q/health/live
curl http://localhost:8080/q/health/ready
```

---

## Next Steps

After completing this module, you have mastered:

✅ **GraphQL APIs** - Alternative to REST
✅ **Caching** - Performance optimization
✅ **Metrics** - Observability and monitoring
✅ **Advanced Patterns** - Production-ready code

### Continue Learning

1. **Implement gRPC services** for high-performance APIs
2. **Build custom extensions** to extend Quarkus
3. **Create multi-module projects** for large applications
4. **Deploy to production** with Kubernetes

---

<div align="center">

**Module 12 Complete! 🎉**

**You've completed the entire Quarkus Learning Journey!**

[← Previous Module](../11-Quarkus-Cloud-Native) | [Back to Main](../README.md)

**Congratulations on becoming a Quarkus expert! 🚀**

</div>