# 🧪 Module 10: Testing Strategies

## 🎯 Learning Objectives

By the end of this module, you will understand:

- ✅ Unit testing with JUnit 5
- ✅ Integration testing with Quarkus
- ✅ Mocking with Mockito
- ✅ Database testing with @Transactional
- ✅ REST endpoint testing with REST Assured
- ✅ Test fixtures and setup/teardown
- ✅ Test coverage and best practices

---

## 📚 Table of Contents

1. [Testing Concepts](#testing-concepts)
2. [Testing Pyramid](#testing-pyramid)
3. [Project Structure](#project-structure)
4. [Getting Started](#getting-started)
5. [Testing Examples](#testing-examples)
6. [Running Tests](#running-tests)
7. [Best Practices](#best-practices)
8. [Troubleshooting](#troubleshooting)

---

## 🔑 Testing Concepts

### Types of Tests

| Type | Scope | Speed | Cost | Coverage |
|------|-------|-------|------|----------|
| **Unit** | Single method/class | Very Fast | Low | Narrow |
| **Integration** | Multiple components | Medium | Medium | Medium |
| **End-to-End** | Full system | Slow | High | Broad |

### Testing Pyramid

```
        ╱╲
       ╱  ╲  End-to-End Tests (Few)
      ╱────╲
     ╱      ╲
    ╱        ╲ Integration Tests (Some)
   ╱──────────╲
  ╱            ╲
 ╱              ╲ Unit Tests (Many)
╱────────────────╲
```

### Test Annotations

| Annotation | Purpose |
|-----------|---------|
| `@Test` | Marks a test method |
| `@BeforeEach` | Runs before each test |
| `@AfterEach` | Runs after each test |
| `@BeforeAll` | Runs once before all tests |
| `@AfterAll` | Runs once after all tests |
| `@Transactional` | Wraps test in transaction |
| `@QuarkusTest` | Enables Quarkus testing |

---

## 📁 Project Structure

```
testing-demo/
├── src/
│   ├── main/
│   │   ├── java/com/learning/
│   │   │   ├── model/
│   │   │   │   └── Product.java
│   │   │   ├── service/
│   │   │   │   ├── ProductService.java
│   │   │   │   ├── PaymentService.java
│   │   │   │   └── NotificationService.java
│   │   │   └── resource/
│   │   │       └── ProductResource.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       ├── java/com/learning/
│       │   ├── service/
│       │   │   ├── ProductServiceTest.java
│       │   │   └── PaymentServiceTest.java
│       │   └── resource/
│       │       └── ProductResourceTest.java
│       └── resources/
│           └── application-test.properties
├── pom.xml
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- Docker (for database testing)

### Installation

1. **Navigate to the project:**
```bash
cd 10-Testing-Strategies/testing-demo
```

2. **Run all tests:**
```bash
./mvnw test
```

3. **Run specific test class:**
```bash
./mvnw test -Dtest=ProductServiceTest
```

4. **Run with coverage:**
```bash
./mvnw test jacoco:report
```

---

## 🧪 Testing Examples

### Unit Test Example

```java
@QuarkusTest
class ProductServiceTest {

    @Inject
    ProductService productService;

    @BeforeEach
    @Transactional
    void setUp() {
        Product.deleteAll();
    }

    @Test
    @Transactional
    void testCreateProduct() {
        Product product = new Product("Laptop", "High-performance laptop", 
                                     new BigDecimal("999.99"), 10);
        Product created = productService.createProduct(product);

        assertNotNull(created.id);
        assertEquals("Laptop", created.name);
        assertEquals(new BigDecimal("999.99"), created.price);
    }
}
```

### Integration Test Example

```java
@QuarkusTest
class ProductResourceTest {

    @Test
    void testCreateProduct() {
        Product product = new Product("Mouse", "Wireless mouse", 
                                     new BigDecimal("29.99"), 50);

        given()
                .contentType(ContentType.JSON)
                .body(product)
                .when()
                .post("/api/products")
                .then()
                .statusCode(201)
                .body("name", equalTo("Mouse"))
                .body("price", equalTo(29.99f));
    }
}
```

### Mocking Example

```java
@QuarkusTest
class OrderServiceTest {

    @InjectMock
    PaymentService paymentService;

    @Inject
    OrderService orderService;

    @Test
    void testOrderWithMockedPayment() {
        // Mock payment service
        Mockito.when(paymentService.processPayment(any(), any()))
               .thenReturn(true);

        // Test order creation
        Order order = orderService.createOrder(new Order(...));

        assertNotNull(order.id);
        Mockito.verify(paymentService).processPayment(any(), any());
    }
}
```

---

## 🧪 Test Coverage

### ProductServiceTest (11 tests)
- ✅ Create product
- ✅ Get product by ID
- ✅ Get product by ID not found
- ✅ Get all products
- ✅ Get active products
- ✅ Update product
- ✅ Delete product
- ✅ Reduce stock
- ✅ Reduce stock insufficient
- ✅ Get products by price range
- ✅ Get low stock products

### PaymentServiceTest (16 tests)
- ✅ Valid card number
- ✅ Invalid card number
- ✅ Card number with spaces
- ✅ Card number with dashes
- ✅ Empty card number
- ✅ Null card number
- ✅ Card number too short
- ✅ Card number too long
- ✅ Card number with letters
- ✅ Process payment valid amount
- ✅ Process payment zero amount
- ✅ Process payment negative amount
- ✅ Process payment null amount
- ✅ Process payment invalid card
- ✅ Calculate tax
- ✅ Calculate total

### ProductResourceTest (11 tests)
- ✅ Get all products
- ✅ Get all products with data
- ✅ Create product
- ✅ Get product by ID
- ✅ Get product by ID not found
- ✅ Update product
- ✅ Update product not found
- ✅ Delete product
- ✅ Delete product not found
- ✅ Product service health

**Total: 38 tests**

---

## 🏆 Best Practices

### 1. Test Naming

```java
// ✓ Correct - descriptive names
void testCreateProductWithValidData() { }
void testGetProductByIdNotFound() { }
void testReduceStockInsufficientStock() { }

// ✗ Incorrect - vague names
void test1() { }
void testProduct() { }
void testMethod() { }
```

### 2. Arrange-Act-Assert Pattern

```java
@Test
void testCreateProduct() {
    // Arrange - set up test data
    Product product = new Product("Laptop", "Gaming laptop", 
                                 new BigDecimal("999.99"), 10);

    // Act - perform the action
    Product created = productService.createProduct(product);

    // Assert - verify the result
    assertNotNull(created.id);
    assertEquals("Laptop", created.name);
}
```

### 3. Test Isolation

```java
@QuarkusTest
class ProductServiceTest {

    @BeforeEach
    @Transactional
    void setUp() {
        // Clear data before each test
        Product.deleteAll();
    }

    // Each test starts with clean state
}
```

### 4. Use Fixtures

```java
@QuarkusTest
class ProductServiceTest {

    private Product createTestProduct() {
        return new Product("Test Product", "Test Description", 
                         new BigDecimal("50.00"), 10);
    }

    @Test
    @Transactional
    void testCreateProduct() {
        Product product = createTestProduct();
        Product created = productService.createProduct(product);
        assertNotNull(created.id);
    }
}
```

### 5. Test Edge Cases

```java
@Test
void testProcessPaymentZeroAmount() {
    BigDecimal amount = BigDecimal.ZERO;
    boolean result = paymentService.processPayment(amount, cardNumber);
    assertFalse(result);
}

@Test
void testProcessPaymentNegativeAmount() {
    BigDecimal amount = new BigDecimal("-50.00");
    boolean result = paymentService.processPayment(amount, cardNumber);
    assertFalse(result);
}

@Test
void testProcessPaymentNullAmount() {
    BigDecimal amount = null;
    boolean result = paymentService.processPayment(amount, cardNumber);
    assertFalse(result);
}
```

### 6. Verify Interactions

```java
@Test
void testOrderCreation() {
    // Create order
    Order order = orderService.createOrder(new Order(...));

    // Verify payment service was called
    Mockito.verify(paymentService).processPayment(any(), any());
    
    // Verify notification service was called
    Mockito.verify(notificationService).sendEmail(any(), any(), any());
}
```

---

## 🏃 Running Tests

### Run All Tests

```bash
./mvnw test
```

### Run Specific Test Class

```bash
./mvnw test -Dtest=ProductServiceTest
```

### Run Specific Test Method

```bash
./mvnw test -Dtest=ProductServiceTest#testCreateProduct
```

### Run with Coverage Report

```bash
./mvnw test jacoco:report
# Report generated in: target/site/jacoco/index.html
```

### Run Tests in Parallel

```bash
./mvnw test -DparallelTestCount=4
```

### Run Tests with Logging

```bash
./mvnw test -X
```

---

## 🐛 Troubleshooting

### Issue: Tests Fail with "Connection refused"

**Symptom:** Database connection errors

**Solution:**
1. Ensure database is running
2. Check database configuration in `application-test.properties`
3. Use H2 in-memory database for tests

### Issue: @Transactional Not Working

**Symptom:** Data persists between tests

**Solution:**
1. Add `@Transactional` to test method
2. Ensure `@BeforeEach` clears data
3. Check transaction configuration

### Issue: Mocking Not Working

**Symptom:** Mock not being injected

**Solution:**
1. Use `@InjectMock` annotation
2. Ensure Mockito dependency is in pom.xml
3. Check mock setup is correct

### Issue: REST Assured Tests Fail

**Symptom:** 404 or connection errors

**Solution:**
1. Ensure application is running
2. Check endpoint paths
3. Verify request/response format

---

## 📖 Additional Resources

### Official Documentation
- [JUnit 5 Documentation](https://junit.org/junit5/docs/current/user-guide/)
- [Quarkus Testing Guide](https://quarkus.io/guides/getting-started-testing)
- [REST Assured Documentation](https://rest-assured.io/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)

### Related Modules
- [Module 04: REST Services](../04-REST-Services)
- [Module 05: Persistence with Panache](../05-Database-Panache)
- [Module 09: Security & JWT](../09-Security-JWT)

---

## 🎓 Quiz

1. **What is the testing pyramid?**
   - A: Many unit tests, some integration tests, few end-to-end tests
   - B: Few unit tests, many integration tests, many end-to-end tests
   - C: Equal number of all test types
   - D: Only unit tests

2. **What does @Transactional do in tests?**
   - A: Wraps test in a database transaction
   - B: Enables parallel test execution
   - C: Mocks database calls
   - D: Clears database before test

3. **What is the Arrange-Act-Assert pattern?**
   - A: Set up data, perform action, verify result
   - B: Perform action, set up data, verify result
   - C: Verify result, set up data, perform action
   - D: Set up data, verify result, perform action

4. **What annotation marks a test method?**
   - A: `@TestMethod`
   - B: `@Test`
   - C: `@Testing`
   - D: `@UnitTest`

5. **What is test isolation?**
   - A: Each test runs independently with clean state
   - B: Tests share data between runs
   - C: Tests run in parallel
   - D: Tests are not executed

**Answers:** 1-A, 2-A, 3-A, 4-B, 5-A

---

## 🎯 Next Steps

After completing this module:

1. ✅ Understand testing pyramid and strategies
2. ✅ Write unit tests with JUnit 5
3. ✅ Write integration tests with REST Assured
4. ✅ Use mocking with Mockito
5. ✅ Achieve high test coverage
6. ➡️ Move to [Module 11: Cloud Native & GraalVM](../11-Quarkus-Cloud-Native)

---

<div align="center">

**Module 10 Complete! 🎉**

[← Previous Module](../09-Security-JWT) | [Next Module →](../11-Quarkus-Cloud-Native)

</div>