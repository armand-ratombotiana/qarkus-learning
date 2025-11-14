# Module 06: DevServices - Zero Configuration Development

Complete implementation demonstrating Quarkus DevServices for automatic provisioning of PostgreSQL and Redis containers during development and testing.

## 🎯 Learning Objectives

- Understand DevServices and zero-config development
- Use automatic PostgreSQL container provisioning
- Use automatic Redis container provisioning
- Configure DevServices options
- Test with DevServices
- Understand when DevServices are active
- Use Redis for caching

## 📦 What is DevServices?

**DevServices** automatically starts and configures external services (databases, message brokers, caches) in Docker containers when you run your application in dev or test mode.

### Key Benefits

✅ **Zero Configuration** - No manual setup required
✅ **Automatic Provisioning** - Containers start/stop automatically
✅ **Consistent Environments** - Same setup for all developers
✅ **Fast Development** - No manual service management
✅ **Test Isolation** - Fresh containers for each test run
✅ **Production-Ready** - Same code works with real services

### When DevServices are Active

- ✅ `./mvnw quarkus:dev` (Development mode)
- ✅ `./mvnw test` (Test mode)
- ❌ `java -jar app.jar` (Production - uses configured services)

## 📦 Project Structure

```
product-catalog/
├── src/main/java/com/learning/
│   ├── entity/
│   │   └── Product.java                 # Panache entity
│   ├── service/
│   │   └── CacheService.java            # Redis caching
│   └── resource/
│       ├── ProductResource.java         # Product CRUD + Cache
│       └── CacheResource.java           # Cache operations
├── src/main/resources/
│   ├── application.properties           # DevServices config
│   └── import.sql                       # Initial data
└── src/test/java/com/learning/
    ├── ProductResourceTest.java         # 14 tests
    └── CacheResourceTest.java           # 9 tests
```

## 🚀 Quick Start

### Prerequisites

**Only Docker is required!** No PostgreSQL or Redis installation needed.

```bash
# Ensure Docker is running
docker ps
```

### Run with DevServices

```bash
cd 06-DevServices/product-catalog

# Start in dev mode (DevServices auto-start PostgreSQL + Redis)
./mvnw quarkus:dev

# Watch the console:
# - PostgreSQL container starting...
# - Redis container starting...
# - Application ready!
```

**That's it!** PostgreSQL and Redis are running in Docker automatically.

### Run Tests

```bash
# Tests automatically start fresh containers
./mvnw test
```

## 📚 Key Concepts

### 1. DevServices Configuration

**Minimal Configuration (DevServices active):**
```properties
# DevServices enabled by default in dev/test mode
quarkus.devservices.enabled=true

# Optional: Customize container images
quarkus.datasource.devservices.image-name=postgres:16
quarkus.redis.devservices.image-name=redis:7
```

**Production Configuration:**
```properties
# These are only used in production mode
quarkus.datasource.db-kind=postgresql
quarkus.datasource.username=postgres
quarkus.datasource.password=postgres
quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/productdb

quarkus.redis.hosts=redis://localhost:6379
```

### 2. How DevServices Work

```
Development/Test Mode:
┌─────────────────────────────────────────┐
│  Quarkus detects no database configured │
│  ↓                                       │
│  Starts PostgreSQL container            │
│  Starts Redis container                 │
│  ↓                                       │
│  Injects connection details              │
│  ↓                                       │
│  Application connects automatically      │
└─────────────────────────────────────────┘

Production Mode:
┌─────────────────────────────────────────┐
│  Uses application.properties config     │
│  Connects to real PostgreSQL            │
│  Connects to real Redis                 │
└─────────────────────────────────────────┘
```

### 3. PostgreSQL DevServices

**Automatic features:**
- Starts `postgres:16` container
- Creates random database name
- Generates random credentials
- Runs `import.sql` for initial data
- Exposes random port
- Stops when application stops

**View container info in dev mode:**
```
Dev Services for the default datasource (postgresql) started
  - container image: postgres:16
  - mapped port: 54321
  - database name: quarkus
  - username: postgres
  - password: randomly-generated
```

### 4. Redis DevServices

**Automatic features:**
- Starts `redis:7` container
- Exposes random port
- No password required
- Stops when application stops

**Using Redis:**
```java
@ApplicationScoped
public class CacheService {

    private final ValueCommands<String, String> cache;

    @Inject
    public CacheService(RedisDataSource redisDataSource) {
        this.cache = redisDataSource.value(String.class);
    }

    public void set(String key, String value) {
        cache.set(key, value, new SetArgs().ex(Duration.ofMinutes(10)));
    }

    public String get(String key) {
        return cache.get(key);
    }
}
```

### 5. Caching Pattern

**Cache-Aside Pattern:**
```java
@GET
@Path("/{id}")
public Response getProductById(@PathParam("id") Long id) {
    // 1. Check cache first
    String cacheKey = "product:" + id;
    String cachedName = cacheService.get(cacheKey);

    if (cachedName != null) {
        LOG.info("Cache HIT");
    } else {
        LOG.info("Cache MISS");
    }

    // 2. Query database
    Product product = Product.findById(id);

    // 3. Update cache
    cacheService.set(cacheKey, product.name);

    return Response.ok(product).build();
}
```

### 6. DevServices for Other Technologies

Quarkus provides DevServices for:

| Service | Dependency | Auto-Started |
|---------|------------|--------------|
| PostgreSQL | `quarkus-jdbc-postgresql` | ✅ |
| MySQL | `quarkus-jdbc-mysql` | ✅ |
| MariaDB | `quarkus-jdbc-mariadb` | ✅ |
| MongoDB | `quarkus-mongodb-client` | ✅ |
| Redis | `quarkus-redis-client` | ✅ |
| Kafka | `quarkus-kafka-client` | ✅ |
| Keycloak | `quarkus-oidc` | ✅ |
| Elasticsearch | `quarkus-elasticsearch` | ✅ |

## 🧪 API Examples

### Products API

**Get all products:**
```bash
curl http://localhost:8080/api/products
```

**Get product by ID (demonstrates caching):**
```bash
curl http://localhost:8080/api/products/1

# Check logs for "Cache HIT" or "Cache MISS"
```

**Search products:**
```bash
curl "http://localhost:8080/api/products/search?name=Laptop"
```

**Get by category:**
```bash
curl http://localhost:8080/api/products/category/Electronics
```

**Get by price range:**
```bash
curl "http://localhost:8080/api/products/price-range?min=0&max=100"
```

**Create product:**
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "SSD 1TB",
    "description": "High-speed storage",
    "price": 149.99,
    "category": "Electronics",
    "stock": 100,
    "active": true
  }'
```

### Cache API

**Set cache value:**
```bash
curl -X POST "http://localhost:8080/api/cache/my-key?ttl=600" \
  -H "Content-Type: text/plain" \
  -d "my-value"
```

**Get cache value:**
```bash
curl http://localhost:8080/api/cache/my-key
```

**Check if key exists:**
```bash
curl -I http://localhost:8080/api/cache/my-key
# 200 OK = exists
# 404 Not Found = doesn't exist
```

**Increment counter:**
```bash
curl -X POST http://localhost:8080/api/cache/visit-counter/increment
curl -X POST http://localhost:8080/api/cache/visit-counter/increment
# Returns incremented value
```

**Get product statistics:**
```bash
curl http://localhost:8080/api/cache/stats/products
# {"created": "5", "deleted": "2"}
```

**Delete cache:**
```bash
curl -X DELETE http://localhost:8080/api/cache/my-key
```

## 🧪 Testing with DevServices

**Fresh containers for every test run:**

```java
@QuarkusTest
public class ProductResourceTest {

    @Test
    public void testGetAllProducts() {
        // PostgreSQL container automatically started
        // Redis container automatically started
        given()
            .when().get("/api/products")
            .then()
            .statusCode(200);
    }
}
```

**Test execution flow:**
```
1. Maven starts test
2. Quarkus detects test mode
3. Starts PostgreSQL container
4. Starts Redis container
5. Runs import.sql
6. Executes tests
7. Stops containers
```

**Run tests:**
```bash
./mvnw test

# Output shows:
# [INFO] Starting PostgreSQL devservice...
# [INFO] Starting Redis devservice...
# [INFO] Running tests...
# [INFO] Tests run: 23, Failures: 0
```

## 🧪 Test Coverage

The project includes **23 comprehensive tests**:

### ProductResourceTest (14 tests)
- ✅ Get all products
- ✅ Get product by ID
- ✅ Get product by ID not found
- ✅ Get products by category
- ✅ Get active products
- ✅ Get in-stock products
- ✅ Search products
- ✅ Get by price range
- ✅ Count products
- ✅ Count by category
- ✅ Create product
- ✅ Update product
- ✅ Update stock
- ✅ Delete product

### CacheResourceTest (9 tests)
- ✅ Set cache
- ✅ Get cache
- ✅ Cache exists
- ✅ Cache not exists
- ✅ Get cache not found
- ✅ Increment cache
- ✅ Decrement cache
- ✅ Get product stats
- ✅ Delete cache

## 🔍 DevServices in Action

### Start Application

```bash
./mvnw quarkus:dev
```

**Console output:**
```
__  ____  __  _____   ___  __ ____  ______
 --/ __ \/ / / / _ | / _ \/ //_/ / / / __/
 -/ /_/ / /_/ / __ |/ , _/ ,< / /_/ /\ \
--\___\_\____/_/ |_/_/|_/_/|_|\____/___/

Dev Services for the default datasource (postgresql) started
  - container image: postgres:16
  - mapped port: 54321

Dev Services for Redis started
  - container image: redis:7
  - mapped port: 63790

Listening on: http://localhost:8080
```

### Check Running Containers

```bash
docker ps

# Output shows:
# CONTAINER ID   IMAGE         PORTS
# abc123...      postgres:16   0.0.0.0:54321->5432/tcp
# def456...      redis:7       0.0.0.0:63790->6379/tcp
```

### Stop Application

```bash
# Press 'q' in dev mode or Ctrl+C
```

**Containers automatically stopped!**

## 🎓 Advanced Configuration

### Custom Database Name

```properties
quarkus.datasource.devservices.db-name=myproductdb
```

### Custom Port (shared mode)

```properties
quarkus.datasource.devservices.port=5432
quarkus.redis.devservices.port=6379
```

### Disable DevServices

```properties
quarkus.devservices.enabled=false
```

### Keep Containers Running

```properties
quarkus.datasource.devservices.shared=true
```

Shared containers stay running between dev mode restarts.

## 🏗️ Architecture

```
┌─────────────────────────────────────────────┐
│          Product Catalog Application        │
├─────────────────────────────────────────────┤
│  ProductResource  →  Product Entity         │
│       ↓                    ↓                │
│  CacheService    →   PostgreSQL             │
│       ↓                (DevServices)        │
│     Redis                                   │
│  (DevServices)                              │
└─────────────────────────────────────────────┘
```

## 🔍 Key Features Demonstrated

1. **Zero Configuration**
   - No database installation
   - No Redis installation
   - Docker handles everything

2. **PostgreSQL DevServices**
   - Automatic container start
   - Schema generation
   - Initial data loading

3. **Redis DevServices**
   - Automatic container start
   - Cache operations
   - Counters and stats

4. **Caching Patterns**
   - Cache-aside pattern
   - TTL (Time To Live)
   - Increment/Decrement

5. **Testing**
   - Fresh containers per test run
   - Isolated test environments
   - Same code as production

## 📖 Learning Path

1. **Start with application.properties** - See DevServices config
2. **Run `./mvnw quarkus:dev`** - Watch containers start
3. **Check `docker ps`** - See running containers
4. **Test ProductResource** - See database in action
5. **Test CacheResource** - See Redis in action
6. **Run tests** - See fresh containers
7. **Stop app** - See containers stop

## 🎓 Quiz

1. What is DevServices and when is it active?
2. Name 5 services that support DevServices
3. How do you disable DevServices?
4. What happens to containers when you stop the app?
5. How does caching improve performance?

## 🚀 Next Steps

- **Module 07**: Reactive Programming with Mutiny
- **Module 08**: Event streaming with Kafka DevServices
- **Module 09**: Security with Keycloak DevServices
- **Module 10**: Advanced testing strategies

## 📚 References

- [Quarkus DevServices Guide](https://quarkus.io/guides/dev-services)
- [PostgreSQL DevServices](https://quarkus.io/guides/databases-dev-services)
- [Redis Guide](https://quarkus.io/guides/redis)
- [Redis DevServices](https://quarkus.io/guides/redis-dev-services)

---

**Module Status**: ✅ Complete - 23 tests, PostgreSQL + Redis auto-provisioned

**Key Takeaway**: DevServices eliminates environment setup complexity by automatically provisioning services in Docker containers. This creates consistent, reproducible development and test environments with zero configuration.
