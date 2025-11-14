#!/bin/bash

# Quarkus Learning Journey - PostgreSQL Setup Script
# This script sets up a PostgreSQL database using Docker for Quarkus development

set -e

echo "=========================================="
echo "PostgreSQL Setup for Quarkus Learning"
echo "=========================================="
echo ""

# Configuration
POSTGRES_VERSION="15-alpine"
CONTAINER_NAME="quarkus-postgres"
POSTGRES_DB="quarkus_db"
POSTGRES_USER="quarkus"
POSTGRES_PASSWORD="quarkus"
POSTGRES_PORT="5432"

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    echo "❌ Docker is not installed. Please install Docker first."
    echo "Visit: https://docs.docker.com/get-docker/"
    exit 1
fi

echo "✅ Docker is installed"

# Check if container already exists
if [ "$(docker ps -aq -f name=$CONTAINER_NAME)" ]; then
    echo ""
    echo "⚠️  Container '$CONTAINER_NAME' already exists"
    read -p "Do you want to remove it and create a new one? (y/n): " -n 1 -r
    echo ""
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        echo "🗑️  Removing existing container..."
        docker rm -f $CONTAINER_NAME
    else
        echo "✋ Keeping existing container"
        exit 0
    fi
fi

# Pull PostgreSQL image
echo ""
echo "📦 Pulling PostgreSQL $POSTGRES_VERSION image..."
docker pull postgres:$POSTGRES_VERSION

# Start PostgreSQL container
echo ""
echo "🚀 Starting PostgreSQL container..."
docker run -d \
    --name $CONTAINER_NAME \
    -e POSTGRES_DB=$POSTGRES_DB \
    -e POSTGRES_USER=$POSTGRES_USER \
    -e POSTGRES_PASSWORD=$POSTGRES_PASSWORD \
    -p $POSTGRES_PORT:5432 \
    postgres:$POSTGRES_VERSION

# Wait for PostgreSQL to be ready
echo ""
echo "⏳ Waiting for PostgreSQL to be ready..."
sleep 5

# Check if PostgreSQL is running
if [ "$(docker ps -q -f name=$CONTAINER_NAME)" ]; then
    echo ""
    echo "✅ PostgreSQL is running!"
    echo ""
    echo "=========================================="
    echo "Connection Details:"
    echo "=========================================="
    echo "Host:     localhost"
    echo "Port:     $POSTGRES_PORT"
    echo "Database: $POSTGRES_DB"
    echo "Username: $POSTGRES_USER"
    echo "Password: $POSTGRES_PASSWORD"
    echo ""
    echo "JDBC URL: jdbc:postgresql://localhost:$POSTGRES_PORT/$POSTGRES_DB"
    echo ""
    echo "=========================================="
    echo "Quarkus Configuration:"
    echo "=========================================="
    echo ""
    echo "Add to your application.properties:"
    echo ""
    echo "quarkus.datasource.db-kind=postgresql"
    echo "quarkus.datasource.username=$POSTGRES_USER"
    echo "quarkus.datasource.password=$POSTGRES_PASSWORD"
    echo "quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:$POSTGRES_PORT/$POSTGRES_DB"
    echo ""
    echo "=========================================="
    echo "Useful Commands:"
    echo "=========================================="
    echo ""
    echo "Stop:    docker stop $CONTAINER_NAME"
    echo "Start:   docker start $CONTAINER_NAME"
    echo "Remove:  docker rm -f $CONTAINER_NAME"
    echo "Logs:    docker logs $CONTAINER_NAME"
    echo "Shell:   docker exec -it $CONTAINER_NAME psql -U $POSTGRES_USER -d $POSTGRES_DB"
    echo ""
else
    echo "❌ Failed to start PostgreSQL container"
    exit 1
fi
