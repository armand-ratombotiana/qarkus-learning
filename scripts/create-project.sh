#!/bin/bash

# Quarkus Learning Journey - Project Creation Script
# Interactive script to create new Quarkus projects with common extensions

set -e

echo "=========================================="
echo "Quarkus Project Creator"
echo "=========================================="
echo ""

# Check if Quarkus CLI is installed
if ! command -v quarkus &> /dev/null; then
    echo "⚠️  Quarkus CLI is not installed"
    echo ""
    echo "Would you like to use Maven instead? (y/n)"
    read -r use_maven

    if [[ ! $use_maven =~ ^[Yy]$ ]]; then
        echo ""
        echo "Install Quarkus CLI:"
        echo "https://quarkus.io/guides/cli-tooling"
        exit 1
    fi
    USE_MAVEN=true
else
    echo "✅ Quarkus CLI detected"
    USE_MAVEN=false
fi

# Get project details
echo ""
echo "Project Configuration:"
echo "----------------------"

read -p "Group ID (default: com.learning): " GROUP_ID
GROUP_ID=${GROUP_ID:-com.learning}

read -p "Artifact ID (default: my-quarkus-app): " ARTIFACT_ID
ARTIFACT_ID=${ARTIFACT_ID:-my-quarkus-app}

# Select project type
echo ""
echo "Select project type:"
echo "1) REST API (basic)"
echo "2) REST API with Database (Panache + PostgreSQL)"
echo "3) Reactive REST API"
echo "4) Messaging App (Kafka)"
echo "5) Full Stack (REST + Database + Security)"
echo "6) Custom (select extensions manually)"
read -p "Choice (1-6): " PROJECT_TYPE

# Define extensions based on project type
case $PROJECT_TYPE in
    1)
        EXTENSIONS="rest,rest-jackson,hibernate-validator,smallrye-openapi"
        echo "📦 REST API project selected"
        ;;
    2)
        EXTENSIONS="rest,rest-jackson,hibernate-orm-panache,jdbc-postgresql,hibernate-validator,smallrye-openapi"
        echo "📦 REST API + Database project selected"
        ;;
    3)
        EXTENSIONS="rest,resteasy-reactive-jackson,hibernate-reactive-panache,reactive-pg-client,hibernate-validator,smallrye-openapi"
        echo "📦 Reactive REST API project selected"
        ;;
    4)
        EXTENSIONS="rest,rest-jackson,smallrye-reactive-messaging-kafka"
        echo "📦 Messaging App project selected"
        ;;
    5)
        EXTENSIONS="rest,rest-jackson,hibernate-orm-panache,jdbc-postgresql,hibernate-validator,security-jwt,smallrye-openapi,smallrye-health"
        echo "📦 Full Stack project selected"
        ;;
    6)
        echo ""
        echo "Available extensions:"
        echo "  - rest, rest-jackson"
        echo "  - hibernate-orm-panache, jdbc-postgresql"
        echo "  - hibernate-validator"
        echo "  - security-jwt"
        echo "  - smallrye-reactive-messaging-kafka"
        echo "  - smallrye-openapi"
        echo "  - smallrye-health"
        echo ""
        read -p "Enter extensions (comma-separated): " EXTENSIONS
        ;;
    *)
        echo "❌ Invalid choice"
        exit 1
        ;;
esac

# Create project
echo ""
echo "=========================================="
echo "Creating project..."
echo "=========================================="
echo ""
echo "Group ID:    $GROUP_ID"
echo "Artifact ID: $ARTIFACT_ID"
echo "Extensions:  $EXTENSIONS"
echo ""

if [ "$USE_MAVEN" = true ]; then
    mvn io.quarkus:quarkus-maven-plugin:3.15.1:create \
        -DprojectGroupId=$GROUP_ID \
        -DprojectArtifactId=$ARTIFACT_ID \
        -Dextensions="$EXTENSIONS" \
        -DnoCode
else
    quarkus create app $GROUP_ID:$ARTIFACT_ID \
        --extension="$EXTENSIONS" \
        --no-code
fi

# Navigate to project directory
cd $ARTIFACT_ID

echo ""
echo "✅ Project created successfully!"
echo ""
echo "=========================================="
echo "Next Steps:"
echo "=========================================="
echo ""
echo "1. Navigate to project:"
echo "   cd $ARTIFACT_ID"
echo ""
echo "2. Start dev mode:"
echo "   ./mvnw quarkus:dev"
echo ""
echo "3. Access Dev UI:"
echo "   http://localhost:8080/q/dev-ui"
echo ""

# Add configuration based on project type
if [[ $PROJECT_TYPE == "2" ]] || [[ $PROJECT_TYPE == "5" ]]; then
    echo "4. Setup PostgreSQL:"
    echo "   Run: ../setup-postgres.sh"
    echo ""
    echo "5. Add to application.properties:"
    echo "   quarkus.datasource.db-kind=postgresql"
    echo "   quarkus.datasource.username=quarkus"
    echo "   quarkus.datasource.password=quarkus"
    echo "   quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/quarkus_db"
    echo "   quarkus.hibernate-orm.database.generation=drop-and-create"
    echo ""
fi

if [[ $PROJECT_TYPE == "4" ]]; then
    echo "4. Setup Kafka:"
    echo "   Run: ../setup-kafka.sh"
    echo ""
fi

echo "=========================================="
echo "Happy coding with Quarkus! 🚀"
echo "=========================================="
