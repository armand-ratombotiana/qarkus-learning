# 📬 Module 08: Kafka Messaging & Event-Driven Architecture

## 🎯 Learning Objectives

By the end of this module, you will understand:

- ✅ Event-driven architecture patterns
- ✅ Apache Kafka fundamentals
- ✅ SmallRye Reactive Messaging integration
- ✅ Producer and Consumer patterns
- ✅ Message serialization and deserialization
- ✅ Error handling in event-driven systems
- ✅ Testing Kafka applications

---

## 📚 Table of Contents

1. [Architecture Overview](#architecture-overview)
2. [Key Concepts](#key-concepts)
3. [Project Structure](#project-structure)
4. [Getting Started](#getting-started)
5. [API Examples](#api-examples)
6. [Testing](#testing)
7. [Best Practices](#best-practices)
8. [Troubleshooting](#troubleshooting)

---

## 🏗️ Architecture Overview

### Event-Driven Flow

```
┌─────────────────────────────────────────────────────────────┐
│                    Event-Driven System                      │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  REST API                                                   │
│    │                                                        │
│    ├─→ POST /api/orders/create                             │
│    │       │                                                │
│    │       └─→ OrderProducer                               │
│    │              │                                         │
│    │              └─→ Kafka Topic: "orders"                │
│    │                     │                                  │
│    │                     ├─→ OrderConsumer                 │
│    │                     │       │                          │
│    │                     │       └─→ NotificationProducer  │
│    │                     │              │                   │
│    │                     │              └─→ Kafka Topic: "notifications"
│    │                     │                     │            │
│    │                     │                     └─→ NotificationConsumer
│    │                     │                            │     │
│    │                     │                            └─→ Send Email/SMS
│    │                     │                                  │
│    └─→ POST /api/notifications/send                        │
│            │                                                │
│            └─→ NotificationProducer                        │
│                   │                                         │
│                   └─→ Kafka Topic: "notifications"         │
│                          │                                  │
│                          └─→ NotificationConsumer          │
│                                 │                           │
│                                 └─→ Send Email/SMS         │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### Key Components

| Component | Purpose |
|-----------|---------|
| **OrderProducer** | Publishes order events to Kafka |
| **OrderConsumer** | Consumes order events and processes them |
| **NotificationProducer** | Publishes notification events to Kafka |
| **NotificationConsumer** | Consumes notifications and sends them |
| **OrderResource** | REST API for order management |
| **NotificationResource** | REST API for notification management |

---

## 🔑 Key Concepts

### 1. Event-Driven Architecture

Event-driven architecture is a software design pattern that promotes the production, detection, consumption, and reaction to events.

**Benefits:**
- Loose coupling between services
- Asynchronous processing
- Scalability
- Real-time data processing

### 2. Apache Kafka

Kafka is a distributed event streaming platform that allows you to:
- Publish and subscribe to streams of records
- Store streams of records in a fault-tolerant way
- Process streams of records as they occur

**Key Concepts:**
- **Topic**: A category or feed name to which records are published
- **Producer**: An application that publishes records to a topic
- **Consumer**: An application that subscribes to topics and processes records
- **Partition**: Topics are divided into partitions for parallelism
- **Consumer Group**: Multiple consumers can form a group to consume from a topic

### 3. SmallRye Reactive Messaging

SmallRye Reactive Messaging is a framework for building event-driven applications with Quarkus.

**Key Annotations:**
- `@Outgoing`: Marks a method that produces messages
- `@Incoming`: Marks a method that consumes messages
- `@Channel`: Injects a channel for sending messages

### 4. Message Serialization

Messages are serialized to JSON format for transmission over Kafka.

```java
// Configuration in application.properties
mp.messaging.outgoing.orders-out.value.serializer=io.quarkus.kafka.client.serialization.ObjectMapperSerializer
mp.messaging.incoming.orders-in.value.deserializer=io.quarkus.kafka.client.serialization.ObjectMapperDeserializer
```

---

## 📁 Project Structure

```
event-driven-app/
├── src/
│   ├── main/
│   │   ├── java/com/learning/
│   │   │   ├── model/
│   │   │   │   ├── OrderEvent.java
│   │   │   │   └── NotificationEvent.java
│   │   │   ├── producer/
│   │   │   │   ├── OrderProducer.java
│   │   │   │   └── NotificationProducer.java
│   │   │   ├── consumer/
│   │   │   │   ├── OrderConsumer.java
│   │   │   │   └── NotificationConsumer.java
│   │   │   └── resource/
│   │   │       ├── OrderResource.java
│   │   │       └── NotificationResource.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/learning/
│           ├── OrderResourceTest.java
│           └── NotificationResourceTest.java
├── pom.xml
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- Docker (for Kafka DevServices)

### Installation

1. **Navigate to the project:**
```bash
cd 08-Kafka-Messaging/event-driven-app
```

2. **Run in development mode:**
```bash
./mvnw quarkus:dev
```

The application will automatically start Kafka using DevServices.

3. **Verify the application is running:**
```bash
curl http://localhost:8080/api/orders/health
```

Expected response:
```json
{
  "status": "UP",
  "service": "order-service"
}
```

---

## 📡 API Examples

### Order Management

#### Create an Order

```bash
curl -X POST http://localhost:8080/api/orders/create \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "ORD-001",
    "customerId": "CUST-001",
    "productId": "PROD-001",
    "quantity": 2,
    "price": 50.00,
    "totalAmount": 100.00
  }'
```

Response (201 Created):
```json
{
  "orderId": "ORD-001",
  "customerId": "CUST-001",
  "productId": "PROD-001",
  "quantity": 2,
  "price": 50.00,
  "totalAmount": 100.00,
  "status": "PENDING",
  "timestamp": "2025-01-13T10:30:00"
}
```

#### Get Order Status

```bash
curl http://localhost:8080/api/orders/ORD-001/status
```

Response:
```json
{
  "orderId": "ORD-001",
  "status": "PROCESSING",
  "timestamp": "2025-01-13T10:30:00"
}
```

### Notification Management

#### Send a Notification

```bash
curl -X POST http://localhost:8080/api/notifications/send \
  -H "Content-Type: application/json" \
  -d '{
    "notificationId": "NOTIF-001",
    "orderId": "ORD-001",
    "customerId": "CUST-001",
    "customerEmail": "customer@example.com",
    "message": "Your order has been confirmed",
    "notificationType": "ORDER_CONFIRMATION"
  }'
```

Response (201 Created):
```json
{
  "notificationId": "NOTIF-001",
  "orderId": "ORD-001",
  "customerId": "CUST-001",
  "customerEmail": "customer@example.com",
  "message": "Your order has been confirmed",
  "notificationType": "ORDER_CONFIRMATION",
  "status": "PENDING",
  "timestamp": "2025-01-13T10:30:00"
}
```

#### Get Notification Status

```bash
curl http://localhost:8080/api/notifications/NOTIF-001/status
```

Response:
```json
{
  "notificationId": "NOTIF-001",
  "status": "SENT",
  "timestamp": "2025-01-13T10:30:00"
}
```

---

## 🧪 Testing

### Run All Tests

```bash
./mvnw test
```

### Run Specific Test Class

```bash
./mvnw test -Dtest=OrderResourceTest
./mvnw test -Dtest=NotificationResourceTest
```

### Test Coverage

The test suite includes:

**OrderResourceTest (6 tests)**
- ✅ Create order successfully
- ✅ Create order without customer ID (validation)
- ✅ Create order with invalid amount (validation)
- ✅ Get order status
- ✅ Order service health check
- ✅ Order event published to Kafka

**NotificationResourceTest (6 tests)**
- ✅ Send notification successfully
- ✅ Send notification without customer ID (validation)
- ✅ Send notification without message (validation)
- ✅ Get notification status
- ✅ Notification service health check
- ✅ Notification event published to Kafka

**Total: 12 tests**

---

## 🏆 Best Practices

### 1. Error Handling

Always handle errors gracefully in consumers:

```java
@Incoming("orders-in")
public Uni<Void> processOrderEvent(OrderEvent orderEvent) {
    return notificationProducer.publishNotificationEvent(notificationEvent)
            .invoke(() -> orderEvent.setStatus("CONFIRMED"))
            .onFailure().invoke(throwable -> {
                orderEvent.setStatus("FAILED");
                LOGGER.error("Failed to process order", throwable);
            });
}
```

### 2. Message Validation

Always validate messages before processing:

```java
if (orderEvent.getOrderId() == null || orderEvent.getOrderId().isEmpty()) {
    LOGGER.error("Invalid order event: missing order ID");
    return Uni.createFrom().voidItem();
}
```

### 3. Idempotency

Design consumers to be idempotent (safe to process the same message multiple times):

```java
// Use unique IDs to detect duplicate processing
String messageKey = orderEvent.getOrderId();
if (alreadyProcessed(messageKey)) {
    return Uni.createFrom().voidItem();
}
```

### 4. Logging

Use structured logging for better observability:

```java
LOGGER.info("Processing order: {}", orderEvent.getOrderId());
LOGGER.error("Failed to process order: {}", orderEvent.getOrderId(), throwable);
```

### 5. Configuration

Externalize Kafka configuration:

```properties
# application.properties
kafka.bootstrap.servers=localhost:9092
mp.messaging.outgoing.orders-out.topic=orders
mp.messaging.incoming.orders-in.topic=orders
```

---

## 🔧 Configuration

### Kafka Configuration (application.properties)

```properties
# Kafka Bootstrap Servers
kafka.bootstrap.servers=localhost:9092

# Order Events Channel (Outgoing)
mp.messaging.outgoing.orders-out.connector=smallrye-kafka
mp.messaging.outgoing.orders-out.topic=orders
mp.messaging.outgoing.orders-out.value.serializer=io.quarkus.kafka.client.serialization.ObjectMapperSerializer

# Order Events Channel (Incoming)
mp.messaging.incoming.orders-in.connector=smallrye-kafka
mp.messaging.incoming.orders-in.topic=orders
mp.messaging.incoming.orders-in.value.deserializer=io.quarkus.kafka.client.serialization.ObjectMapperDeserializer
mp.messaging.incoming.orders-in.auto.offset.reset=earliest

# Notification Events Channel (Outgoing)
mp.messaging.outgoing.notifications-out.connector=smallrye-kafka
mp.messaging.outgoing.notifications-out.topic=notifications
mp.messaging.outgoing.notifications-out.value.serializer=io.quarkus.kafka.client.serialization.ObjectMapperSerializer

# Notification Events Channel (Incoming)
mp.messaging.incoming.notifications-in.connector=smallrye-kafka
mp.messaging.incoming.notifications-in.topic=notifications
mp.messaging.incoming.notifications-in.value.deserializer=io.quarkus.kafka.client.serialization.ObjectMapperDeserializer
mp.messaging.incoming.notifications-in.auto.offset.reset=earliest

# DevServices
quarkus.devservices.enabled=true
quarkus.kafka.devservices.image-name=confluentinc/cp-kafka:7.5.0
```

---

## 🐛 Troubleshooting

### Issue: Kafka Connection Failed

**Symptom:** `Connection refused` error

**Solution:**
1. Ensure Docker is running
2. Check DevServices is enabled in `application.properties`
3. Verify Kafka container is running: `docker ps | grep kafka`

### Issue: Messages Not Being Consumed

**Symptom:** Messages published but not consumed

**Solution:**
1. Check consumer group offset: `kafka-consumer-groups --list`
2. Verify topic exists: `kafka-topics --list`
3. Check consumer logs for errors
4. Ensure `@Incoming` annotation is present on consumer method

### Issue: Serialization Error

**Symptom:** `SerializationException` when publishing messages

**Solution:**
1. Verify model classes have no-arg constructors
2. Check `@JsonProperty` annotations are correct
3. Ensure serializer/deserializer configuration is correct

### Issue: Tests Failing

**Symptom:** Test failures with Kafka

**Solution:**
1. Use `@QuarkusTestResource(KafkaCompanionTestResource.class)`
2. Inject `KafkaCompanion` for test assertions
3. Ensure test topics are created before consuming

---

## 📖 Additional Resources

### Official Documentation
- [Quarkus Kafka Guide](https://quarkus.io/guides/kafka)
- [SmallRye Reactive Messaging](https://smallrye.io/smallrye-reactive-messaging/)
- [Apache Kafka Documentation](https://kafka.apache.org/documentation/)

### Related Modules
- [Module 07: Reactive Programming](../07-Reactive-Programming)
- [Module 09: Security & JWT](../09-Security-JWT)
- [Module 10: Testing Strategies](../10-Testing-Strategies)

---

## 🎓 Quiz

1. **What is an event-driven architecture?**
   - A: A system where components communicate through events
   - B: A system where all components are tightly coupled
   - C: A system that only uses REST APIs
   - D: A system that doesn't use databases

2. **What is a Kafka topic?**
   - A: A category or feed name to which records are published
   - B: A database table
   - C: A REST endpoint
   - D: A configuration file

3. **What does `@Incoming` annotation do?**
   - A: Marks a method that consumes messages from a channel
   - B: Marks a method that produces messages
   - C: Marks a REST endpoint
   - D: Marks a database entity

4. **What is idempotency in message processing?**
   - A: Processing the same message multiple times safely
   - B: Processing messages in order
   - C: Processing messages asynchronously
   - D: Processing messages synchronously

5. **What is a consumer group in Kafka?**
   - A: Multiple consumers that share the load of consuming from a topic
   - B: A group of topics
   - C: A group of producers
   - D: A group of brokers

**Answers:** 1-A, 2-A, 3-A, 4-A, 5-A

---

## 🎯 Next Steps

After completing this module:

1. ✅ Understand event-driven architecture
2. ✅ Master Kafka producer and consumer patterns
3. ✅ Implement message validation and error handling
4. ✅ Write tests for Kafka applications
5. ➡️ Move to [Module 09: Security & JWT](../09-Security-JWT)

---

<div align="center">

**Module 08 Complete! 🎉**

[← Previous Module](../07-Reactive-Programming) | [Next Module →](../09-Security-JWT)

</div>