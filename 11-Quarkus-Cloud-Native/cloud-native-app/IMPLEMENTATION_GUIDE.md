# 🚀 Module 11: Cloud Native & GraalVM - Implementation Guide

## 📋 Overview

This guide provides step-by-step instructions for implementing and deploying a cloud-native Quarkus application with GraalVM native image compilation, Docker containerization, and Kubernetes deployment.

---

## 🎯 Learning Objectives

By completing this module, you will:
- ✅ Build native executables with GraalVM
- ✅ Create optimized Docker containers
- ✅ Deploy applications to Kubernetes
- ✅ Implement health checks and monitoring
- ✅ Use ConfigMaps and Secrets
- ✅ Configure horizontal scaling

---

## 📦 Project Structure

```
cloud-native-app/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/learning/
│   │   │       ├── health/
│   │   │       │   ├── LivenessCheck.java
│   │   │       │   └── ReadinessCheck.java
│   │   │       ├── resource/
│   │   │       │   └── CloudNativeResource.java
│   │   │       ├── config/
│   │   │       │   └── AppConfiguration.java
│   │   │       └── service/
│   │   │           └── ConfigService.java
│   │   ├── resources/
│   │   │   ├── application.properties
│   │   │   ├── META-INF/
│   │   │   │   └── resources/
│   │   │   │       └── index.html
│   │   │   └── native/
│   │   │       ├── reflect-config.json
│   │   │       └── resource-config.json
│   │   └── docker/
│   │       ├── Dockerfile.jvm
│   │       ├── Dockerfile.native
│   │       └── Dockerfile.multistage
│   └── test/
│       └── java/
│           └── com/learning/
│               └── resource/
│                   └── CloudNativeResourceTest.java
├── k8s/
│   ├── deployment.yaml
│   ├── service.yaml
│   ├── configmap.yaml
│   ├── secret.yaml
│   └── ingress.yaml
├── pom.xml
└── IMPLEMENTATION_GUIDE.md
```

---

## 🔧 Step 1: Setup Project Dependencies

### Maven Dependencies (pom.xml)

The project includes essential dependencies:

- **quarkus-rest**: RESTful web services
- **quarkus-smallrye-health**: Health check endpoints
- **quarkus-micrometer-registry-prometheus**: Metrics collection
- **quarkus-kubernetes**: Kubernetes resource generation
- **quarkus-kubernetes-config**: ConfigMap/Secret integration
- **quarkus-container-image-docker**: Docker image building

All dependencies are already configured in `pom.xml`.

---

## 🏥 Step 2: Health Checks

### Liveness Probe

The liveness probe checks if the application is running:

**Location**: `src/main/java/com/learning/health/LivenessCheck.java`

```java
@Liveness
@ApplicationScoped
public class LivenessCheck implements HealthCheck {
    @Override
    public HealthCheckResponse call() {
        return HealthCheckResponse.up("Application is alive");
    }
}
```

**Test**:
```bash
curl http://localhost:8080/q/health/live
```

### Readiness Probe

The readiness probe checks if the application is ready to accept traffic:

**Location**: `src/main/java/com/learning/health/ReadinessCheck.java`

```java
@Readiness
@ApplicationScoped
public class ReadinessCheck implements HealthCheck {
    @Override
    public HealthCheckResponse call() {
        // Add custom checks (database, external services, etc.)
        return HealthCheckResponse.up("Application is ready");
    }
}
```

**Test**:
```bash
curl http://localhost:8080/q/health/ready
```

---

## 🔧 Step 3: Configuration Management

### Application Configuration

**Location**: `src/main/resources/application.properties`

Key configurations include:
- HTTP settings
- Health check paths
- Metrics configuration
- Kubernetes resource definitions
- Container image settings

### ConfigMap Integration

ConfigMaps provide externalized configuration:

```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: app-config
data:
  app.environment: production
  app.feature.enabled: "true"
```

### Secret Management

Secrets store sensitive data:

```bash
kubectl create secret generic app-secrets \
  --from-literal=api-key=my-secret-key \
  --from-literal=db-password=secure-password
```

---

## 🐳 Step 4: Docker Containerization

### Build JVM Image

```bash
# Build the application
./mvnw clean package

# Build Docker image
docker build -f src/main/docker/Dockerfile.jvm -t cloud-native-app:jvm .

# Run container
docker run -i --rm -p 8080:8080 cloud-native-app:jvm
```

### Build Native Image

```bash
# Build native executable (using Docker)
./mvnw package -Dnative -Dquarkus.native.container-build=true

# Build Docker image
docker build -f src/main/docker/Dockerfile.native -t cloud-native-app:native .

# Run container
docker run -i --rm -p 8080:8080 cloud-native-app:native
```

### Multi-Stage Build

```bash
# Build everything in one step
docker build -f src/main/docker/Dockerfile.multistage -t cloud-native-app:latest .
```

**Benefits**:
- ✅ Smaller final image size
- ✅ No need for local build tools
- ✅ Consistent build environment
- ✅ Faster startup (native)
- ✅ Lower memory footprint (native)

---

## ☸️ Step 5: Kubernetes Deployment

### Prerequisites

```bash
# Ensure you have kubectl configured
kubectl cluster-info

# Create namespace (optional)
kubectl create namespace quarkus-apps
```

### Generate Kubernetes Resources

Quarkus can auto-generate Kubernetes manifests:

```bash
./mvnw clean package -Dquarkus.kubernetes.deploy=false
```

Generated files will be in `target/kubernetes/`.

### Deploy to Kubernetes

```bash
# Apply ConfigMap
kubectl apply -f k8s/configmap.yaml

# Apply Secrets
kubectl apply -f k8s/secret.yaml

# Deploy application
kubectl apply -f k8s/deployment.yaml

# Create service
kubectl apply -f k8s/service.yaml
```

### Verify Deployment

```bash
# Check pods
kubectl get pods

# Check services
kubectl get services

# Check deployments
kubectl get deployments

# View logs
kubectl logs -f deployment/cloud-native-app

# Check health
kubectl get pods -o json | jq '.items[].status.conditions'
```

---

## 📊 Step 6: Monitoring and Metrics

### Prometheus Metrics

Access metrics endpoint:

```bash
curl http://localhost:8080/q/metrics
```

### Kubernetes Metrics

Configure ServiceMonitor for Prometheus:

```yaml
apiVersion: monitoring.coreos.com/v1
kind: ServiceMonitor
metadata:
  name: cloud-native-app-metrics
spec:
  selector:
    matchLabels:
      app: cloud-native-app
  endpoints:
  - port: http
    path: /q/metrics
```

---

## 🔄 Step 7: Scaling

### Horizontal Pod Autoscaling

```bash
# Create HPA
kubectl autoscale deployment cloud-native-app \
  --cpu-percent=50 \
  --min=2 \
  --max=10

# Check HPA status
kubectl get hpa
```

### Manual Scaling

```bash
# Scale to 5 replicas
kubectl scale deployment cloud-native-app --replicas=5

# Verify
kubectl get pods
```

---

## 🧪 Step 8: Testing

### Run Unit Tests

```bash
./mvnw clean test
```

### Run Integration Tests

```bash
./mvnw clean verify
```

### Test Endpoints

```bash
# Info endpoint
curl http://localhost:8080/api/info

# Version endpoint
curl http://localhost:8080/api/version

# System info
curl http://localhost:8080/api/system

# Environment info
curl http://localhost:8080/api/environment

# Health checks
curl http://localhost:8080/q/health/live
curl http://localhost:8080/q/health/ready

# Metrics
curl http://localhost:8080/q/metrics
```

---

## 🎯 Performance Comparison

### JVM vs Native Image

| Metric | JVM Mode | Native Mode |
|--------|----------|-------------|
| Startup Time | ~2.5s | ~0.016s |
| Memory (RSS) | ~150 MB | ~12 MB |
| Image Size | ~250 MB | ~50 MB |
| Build Time | ~10s | ~2-3 min |
| First Request | Delayed (JIT) | Instant |

---

## 🐛 Troubleshooting

### Native Build Issues

**Problem**: Reflection errors in native mode

**Solution**: Add reflection configuration in `src/main/resources/META-INF/native-image/reflect-config.json`

### Container Issues

**Problem**: Container won't start

**Solution**: Check logs:
```bash
docker logs <container-id>
kubectl logs <pod-name>
```

### Health Check Failures

**Problem**: Readiness probe failing

**Solution**: Increase initial delay:
```properties
quarkus.kubernetes.readiness-probe.initial-delay=15
```

---

## ✅ Verification Checklist

- [ ] Application builds successfully (JVM mode)
- [ ] Application builds successfully (native mode)
- [ ] All unit tests pass
- [ ] Health endpoints respond correctly
- [ ] Metrics endpoint returns data
- [ ] Docker image builds successfully
- [ ] Container runs successfully
- [ ] Kubernetes deployment succeeds
- [ ] Pods are healthy and ready
- [ ] Service is accessible
- [ ] ConfigMap values are injected
- [ ] Secrets are accessible
- [ ] Application scales correctly

---

## 🚀 Next Steps

1. **Implement custom health checks** for external dependencies
2. **Add distributed tracing** with OpenTelemetry
3. **Configure CI/CD pipeline** for automated deployment
4. **Implement graceful shutdown** handling
5. **Add request logging** and audit trails
6. **Configure rate limiting** and circuit breakers
7. **Set up monitoring dashboards** with Grafana

---

## 📚 Additional Resources

- [Quarkus Native Image Guide](https://quarkus.io/guides/building-native-image)
- [Kubernetes Documentation](https://kubernetes.io/docs/)
- [GraalVM Documentation](https://www.graalvm.org/docs/)
- [Prometheus Metrics](https://prometheus.io/docs/)

---

## 🎉 Conclusion

You've successfully:
- ✅ Built a cloud-native Quarkus application
- ✅ Created native executables with GraalVM
- ✅ Containerized the application with Docker
- ✅ Deployed to Kubernetes
- ✅ Implemented health checks and monitoring
- ✅ Configured scaling and resource management

**Your application is now production-ready for cloud deployment!**

---

**Last Updated**: 2025-01-13
**Module**: 11 - Cloud Native & GraalVM
**Status**: Complete ✅
