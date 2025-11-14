# Module 16: Caching Strategies

## 🎯 Overview

This module demonstrates comprehensive **caching strategies** in Quarkus to dramatically improve application performance. Learn how to implement various caching patterns, use both in-memory (Caffeine) and distributed (Redis) caching, and optimize your application for production workloads.

## 📚 Learning Objectives

- Understand different caching patterns and when to use them
- Implement Caffeine cache for in-memory caching
- Configure and use Redis for distributed caching
- Apply cache-aside, write-through, and write-behind patterns
- Implement cache invalidation strategies
- Monitor cache performance with metrics
- Optimize cache configuration for production

## 🏗️ Architecture

```
┌─────────────────┐
│  REST API       │
└────────┬────────┘
         │
┌────────▼────────┐
│  Service Layer  │ ← @CacheResult, @CacheInvalidate
└────────┬────────┘
         │
    ┌────┴────┐
    │         │
┌───▼──┐  ┌──▼────┐
│Cache │  │Database│
└──────┘  └────────┘
   │
┌──▼──────┐
│ Caffeine│ (In-Memory)
│  Redis  │ (Distributed)
└─────────┘
```

## 📦 Features Implemented

### 1. **Caching Patterns**
- ✅ Cache-Aside (Lazy Loading)
- ✅ Write-Through
- ✅ Cache Invalidation
- ✅ Time-based expiration
- ✅ Size-based eviction

### 2. **Cache Providers**
- ✅ Caffeine (In-Memory)
- ✅ Redis (Distributed)
- ✅ Configurable TTL
- ✅ Custom cache names

### 3. **Cache Operations**
- ✅ Get with caching
- ✅ Put with invalidation
- ✅ Delete with invalidation
- ✅ Bulk operations
- ✅ Pattern-based clearing

### 4. **Performance Monitoring**
- ✅ Response time tracking
- ✅ Cache hit/miss metrics
- ✅ Prometheus integration
- ✅ Custom metrics

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- PostgreSQL (or use DevServices)
- Redis (optional, for distributed caching)

### Setup Redis (Optional)

```bash
# Using Docker
docker run -d -p 6379:6379 --name redis redis:latest

# Or using Docker Compose
docker-compose up -d redis
```

### Run the Application

```bash
cd 16-Caching-Strategies/caching-demo

# Development mode
mvn quarkus:dev

# The application will start on http://localhost:8080
```

## 📡 API Endpoints

### Product Endpoints (with Caching)

#### Get Product by ID
```bash
# First call - slow (1000ms+ from database)
curl http://localhost:8080/api/products/1

# Second call - fast (<10ms from cache)
curl http://localhost:8080/api/products/1
```

#### Get Products by Category
```bash
curl http://localhost:8080/api/products/category/Electronics
```

#### Search Products
```bash
curl http://localhost:8080/api/products/search?q=laptop
```

#### Get Products by Price Range
```bash
curl http://localhost:8080/api/products/price-range?min=50&max=500
```

#### Create Product (Invalidates Cache)
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "New Product",
    "description": "Description",
    "price": 99.99,
    "category": "Electronics",
    "stockQuantity": 100,
    "active": true
  }'
```

#### Update Product (Invalidates Cache)
```bash
curl -X PUT http://localhost:8080/api/products/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Updated Product",
    "price": 1399.99
  }'
```

#### Clear Product Cache
```bash
curl -X POST http://localhost:8080/api/products/cache/clear
```

### Cache Management Endpoints

#### Get Cache Statistics
```bash
curl http://localhost:8080/api/cache/stats
```

#### Clear All Caches
```bash
curl -X POST http://localhost:8080/api/cache/clear-all
```

#### Clear Specific Cache
```bash
curl -X POST http://localhost:8080/api/cache/clear/product-cache
```

### Redis Operations

#### Set Value in Redis
```bash
curl -X POST "http://localhost:8080/api/cache/redis/set?key=mykey&value=myvalue&ttl=300"
```

#### Get Value from Redis
```bash
curl http://localhost:8080/api/cache/redis/get/mykey
```

#### Delete Value from Redis
```bash
curl -X DELETE http://localhost:8080/api/cache/redis/delete/mykey
```

#### Check if Key Exists
```bash
curl http://localhost:8080/api/cache/redis/exists/mykey
```

#### Increment Counter
```bash
curl -X POST http://localhost:8080/api/cache/redis/increment/counter
```

#### Clear Keys by Pattern
```bash
curl -X POST "http://localhost:8080/api/cache/redis/clear-pattern?pattern=cache:*"
```

## 🎨 Caching Patterns Explained

### 1. Cache-Aside (Lazy Loading)

**When to Use:** Most common pattern, suitable for read-heavy workloads

**How it Works:**
1. Application checks cache first
2. If miss, fetch from database
3. Store in cache for future requests

**Implementation:**
```java
@CacheResult(cacheName = "product-cache")
public Product getProductById(Long id) {
    return Product.findById(id);
}
```

**Pros:**
- Only caches what's needed
- Cache failures don't affect application
- Simple to implement

**Cons:**
- Cache miss penalty (first request is slow)
- Potential cache stampede

### 2. Write-Through

**When to Use:** When data consistency is critical

**How it Works:**
1. Write to cache and database simultaneously
2. Cache is always up-to-date

**Implementation:**
```java
@Transactional
@CacheInvalidateAll(cacheName = "product-cache")
public Product createProduct(Product product) {
    product.persist();
    return product;
}
```

**Pros:**
- Cache always consistent
- No stale data

**Cons:**
- Write latency (two writes)
- Unused data in cache

### 3. Cache Invalidation

**When to Use:** When data changes frequently

**How it Works:**
1. Remove cache entry when data changes
2. Next read will fetch fresh data

**Implementation:**
```java
@CacheInvalidate(cacheName = "product-cache")
public Product updateProduct(Long id, Product product) {
    // Update logic
}
```

**Strategies:**
- Time-based (TTL)
- Event-based (on update/delete)
- Manual (admin action)

## ⚙️ Configuration

### Caffeine Cache Configuration

```properties
# Enable caching
quarkus.cache.enabled=true
quarkus.cache.type=caffeine

# Product cache
quarkus.cache.caffeine."product-cache".initial-capacity=100
quarkus.cache.caffeine."product-cache".maximum-size=1000
quarkus.cache.caffeine."product-cache".expire-after-write=10M

# User cache
quarkus.cache.caffeine."user-cache".initial-capacity=50
quarkus.cache.caffeine."user-cache".maximum-size=500
quarkus.cache.caffeine."user-cache".expire-after-write=5M
```

### Redis Cache Configuration

```properties
# Redis connection
quarkus.redis.hosts=redis://localhost:6379
quarkus.redis.password=
quarkus.redis.database=0
quarkus.redis.timeout=10s

# Redis cache settings
quarkus.cache.redis.expire-after-write=600s
quarkus.cache.redis.prefix=cache
```

## 📊 Performance Comparison

### Without Cache
```
First Request:  1000ms (database query)
Second Request: 1000ms (database query)
Third Request:  1000ms (database query)
Average:        1000ms
```

### With Cache
```
First Request:  1000ms (database query + cache store)
Second Request: 5ms    (cache hit)
Third Request:  5ms    (cache hit)
Average:        337ms (67% improvement)
```

### Cache Hit Ratio Impact
```
Hit Ratio: 90% → Response Time: 105ms (89% improvement)
Hit Ratio: 95% → Response Time: 55ms  (94% improvement)
Hit Ratio: 99% → Response Time: 15ms  (98% improvement)
```

## 🧪 Testing Cache Behavior

### Test Cache-Aside Pattern

```bash
# Clear cache
curl -X POST http://localhost:8080/api/cache/clear-all

# First call (slow - from database)
time curl http://localhost:8080/api/products/1
# Response time: ~1000ms

# Second call (fast - from cache)
time curl http://localhost:8080/api/products/1
# Response time: ~5ms
```

### Test Cache Invalidation

```bash
# Get product (cached)
curl http://localhost:8080/api/products/1

# Update product (invalidates cache)
curl -X PUT http://localhost:8080/api/products/1 \
  -H "Content-Type: application/json" \
  -d '{"name": "Updated", "price": 1499.99}'

# Get product again (slow - cache miss)
curl http://localhost:8080/api/products/1
```

### Test Redis Caching

```bash
# Set value
curl -X POST "http://localhost:8080/api/cache/redis/set?key=test&value=hello&ttl=60"

# Get value
curl http://localhost:8080/api/cache/redis/get/test

# Wait 60 seconds...

# Get value again (expired)
curl http://localhost:8080/api/cache/redis/get/test
# Returns 404
```

## 📈 Monitoring & Metrics

### Prometheus Metrics

Access metrics at: `http://localhost:8080/q/metrics`

**Cache Metrics:**
```
# Cache hits
cache_gets_total{cache="product-cache",result="hit"}

# Cache misses
cache_gets_total{cache="product-cache",result="miss"}

# Cache evictions
cache_evictions_total{cache="product-cache"}

# Cache size
cache_size{cache="product-cache"}
```

### Custom Response Time Header

Every API response includes:
```
X-Response-Time: 1005ms
```

## 🎓 Best Practices

### 1. Cache Key Design
```java
// Good: Specific, unique keys
@CacheResult(cacheName = "product-cache")
public Product getProductById(Long id) { }

// Bad: Generic keys (causes collisions)
@CacheResult(cacheName = "cache")
public Object getData(String param) { }
```

### 2. TTL Configuration
```properties
# Short TTL for frequently changing data
quarkus.cache.caffeine."user-sessions".expire-after-write=5M

# Long TTL for static data
quarkus.cache.caffeine."product-categories".expire-after-write=1H
```

### 3. Cache Size Limits
```properties
# Prevent memory overflow
quarkus.cache.caffeine."product-cache".maximum-size=1000
```

### 4. Invalidation Strategy
```java
// Invalidate specific entry
@CacheInvalidate(cacheName = "product-cache")
public void updateProduct(Long id) { }

// Invalidate all entries
@CacheInvalidateAll(cacheName = "product-cache")
public void bulkUpdate() { }
```

## 🛠️ Production Considerations

### 1. Cache Warming
```java
@Startup
public class CacheWarmer {
    void warmCache() {
        // Pre-load frequently accessed data
        productService.getAllActiveProducts();
    }
}
```

### 2. Cache Stampede Prevention
```java
// Use synchronized loading
@CacheResult(cacheName = "product-cache", lockTimeout = 5000)
public Product getProduct(Long id) { }
```

### 3. Distributed Caching
- Use Redis for multi-instance deployments
- Ensure cache consistency across instances
- Monitor Redis memory usage

### 4. Cache Monitoring
- Track hit/miss ratios
- Monitor cache size
- Set up alerts for low hit ratios
- Log cache operations

## 🔧 Troubleshooting

### Cache Not Working
```bash
# Check cache is enabled
curl http://localhost:8080/api/cache/stats

# Verify cache configuration
grep "quarkus.cache" src/main/resources/application.properties
```

### Redis Connection Issues
```bash
# Test Redis connection
redis-cli ping

# Check Redis logs
docker logs redis
```

### Performance Issues
```bash
# Monitor cache metrics
curl http://localhost:8080/q/metrics | grep cache

# Check response times
curl -w "@curl-format.txt" http://localhost:8080/api/products/1
```

## 📚 Additional Resources

- [Quarkus Cache Guide](https://quarkus.io/guides/cache)
- [Caffeine Cache](https://github.com/ben-manes/caffeine)
- [Redis Documentation](https://redis.io/documentation)
- [Caching Best Practices](https://aws.amazon.com/caching/best-practices/)

## 🎯 Next Steps

1. Implement cache warming strategies
2. Add cache monitoring dashboard
3. Experiment with different eviction policies
4. Implement distributed caching with Redis
5. Add cache metrics to Grafana
6. Implement cache-aside with fallback

## 📝 Summary

This module provides a complete caching solution with:
- ✅ Multiple caching patterns
- ✅ In-memory and distributed caching
- ✅ Performance optimization
- ✅ Cache management APIs
- ✅ Monitoring and metrics
- ✅ Production-ready configuration

**Performance Improvement:** Up to 98% reduction in response time for cached data!