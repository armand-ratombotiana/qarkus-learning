#!/bin/bash

# Quarkus Learning Journey - Kafka Setup Script
# This script sets up Kafka and Zookeeper using Docker for Quarkus development

set -e

echo "=========================================="
echo "Kafka Setup for Quarkus Learning"
echo "=========================================="
echo ""

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    echo "❌ Docker is not installed. Please install Docker first."
    echo "Visit: https://docs.docker.com/get-docker/"
    exit 1
fi

echo "✅ Docker is installed"

# Check if Docker Compose is installed
if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose is not installed. Please install Docker Compose first."
    echo "Visit: https://docs.docker.com/compose/install/"
    exit 1
fi

echo "✅ Docker Compose is installed"

# Create docker-compose.yml
echo ""
echo "📝 Creating docker-compose.yml..."

cat > docker-compose-kafka.yml << 'EOF'
version: '3.8'

services:
  zookeeper:
    image: confluentinc/cp-zookeeper:7.5.0
    container_name: quarkus-zookeeper
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
      ZOOKEEPER_TICK_TIME: 2000
    ports:
      - "2181:2181"

  kafka:
    image: confluentinc/cp-kafka:7.5.0
    container_name: quarkus-kafka
    depends_on:
      - zookeeper
    ports:
      - "9092:9092"
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://localhost:9092
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
      KAFKA_TRANSACTION_STATE_LOG_MIN_ISR: 1
      KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR: 1

  kafka-ui:
    image: provectuslabs/kafka-ui:latest
    container_name: quarkus-kafka-ui
    depends_on:
      - kafka
    ports:
      - "8081:8080"
    environment:
      KAFKA_CLUSTERS_0_NAME: local
      KAFKA_CLUSTERS_0_BOOTSTRAPSERVERS: kafka:9092
      KAFKA_CLUSTERS_0_ZOOKEEPER: zookeeper:2181
EOF

echo "✅ docker-compose-kafka.yml created"

# Start Kafka
echo ""
echo "🚀 Starting Kafka and Zookeeper..."
docker-compose -f docker-compose-kafka.yml up -d

# Wait for Kafka to be ready
echo ""
echo "⏳ Waiting for Kafka to be ready..."
sleep 10

# Check if Kafka is running
if [ "$(docker ps -q -f name=quarkus-kafka)" ]; then
    echo ""
    echo "✅ Kafka is running!"
    echo ""
    echo "=========================================="
    echo "Connection Details:"
    echo "=========================================="
    echo "Kafka Bootstrap Server: localhost:9092"
    echo "Zookeeper:              localhost:2181"
    echo "Kafka UI:               http://localhost:8081"
    echo ""
    echo "=========================================="
    echo "Quarkus Configuration:"
    echo "=========================================="
    echo ""
    echo "Add to your application.properties:"
    echo ""
    echo "kafka.bootstrap.servers=localhost:9092"
    echo ""
    echo "# Producer example"
    echo "mp.messaging.outgoing.my-channel.connector=smallrye-kafka"
    echo "mp.messaging.outgoing.my-channel.topic=my-topic"
    echo "mp.messaging.outgoing.my-channel.value.serializer=org.apache.kafka.common.serialization.StringSerializer"
    echo ""
    echo "# Consumer example"
    echo "mp.messaging.incoming.my-channel.connector=smallrye-kafka"
    echo "mp.messaging.incoming.my-channel.topic=my-topic"
    echo "mp.messaging.incoming.my-channel.value.deserializer=org.apache.kafka.common.serialization.StringDeserializer"
    echo ""
    echo "=========================================="
    echo "Useful Commands:"
    echo "=========================================="
    echo ""
    echo "Stop:    docker-compose -f docker-compose-kafka.yml stop"
    echo "Start:   docker-compose -f docker-compose-kafka.yml start"
    echo "Remove:  docker-compose -f docker-compose-kafka.yml down"
    echo "Logs:    docker-compose -f docker-compose-kafka.yml logs -f"
    echo ""
    echo "Access Kafka UI at: http://localhost:8081"
    echo ""
else
    echo "❌ Failed to start Kafka"
    exit 1
fi
