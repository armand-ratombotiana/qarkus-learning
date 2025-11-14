# 🚀 Cloud Native Deployment Guide

## Quick Start

### 1. Build JVM Application

```bash
cd 11-Quarkus-Cloud-Native/cloud-native-app

# Build JAR
./mvnw clean package

# Run locally
java -jar target/quarkus-app/quarkus-run.jar

# Test
curl http://localhost:8080/api/info
```

### 2. Build Docker Image (JVM)

```bash
# Build image
docker build -f src/main/docker/Dockerfile.jvm -t cloud-native-app:jvm .

# Run container
docker run -i --rm -p 8080:8080 cloud-native-app:jvm

# Test
curl http://localhost:8080/api/info
```

### 3. Build Native Image

```bash
# Build native executable (requires GraalVM or Mandrel)
./mvnw clean package -Dnative

# Or build in Docker (recommended)
./mvnw clean package -Dnative -Dquarkus.native.container-build=true

# Run native executable
./target/cloud-native-app-1.0.0-runner

# Test
curl http://localhost:8080/api/info
```

### 4. Build Docker Image (Native)

```bash
# Build native image
docker build -f src/main/docker/Dockerfile.native -t cloud-native-app:native .

# Run container
docker run -i --rm -p 8080:8080 cloud-native-app:native

# Test
curl http://localhost:8080/api/info
```

### 5. Multi-Stage Build

```bash
# Build with multi-stage Dockerfile
docker build -f src/main/docker/Dockerfile.multistage -t cloud-native-app:latest .

# Run container
docker run -i --rm -p 8080:8080 cloud-native-app:latest

# Test
curl http://localhost:8080/api/info
```

---

## Kubernetes Deployment

### Prerequisites

- Kubernetes cluster (minikube, kind, or cloud provider)
- kubectl configured
- Docker image pushed to registry

### 1. Create Namespace

```bash
kubectl create namespace cloud-native
```

### 2. Deploy Application

```bash
# Apply ConfigMap and Secrets
kubectl apply -f k8s/configmap.yaml -n cloud-native

# Apply Deployment and Service
kubectl apply -f k8s/deployment.yaml -n cloud-native

# Check status
kubectl get pods -n cloud-native
kubectl get svc -n cloud-native
```

### 3. Verify Deployment

```bash
# Check pod status
kubectl get pods -n cloud-native -w

# View logs
kubectl logs -f deployment/cloud-native-app -n cloud-native

# Port forward
kubectl port-forward svc/cloud-native-app 8080:80 -n cloud-native

# Test
curl http://localhost:8080/api/info
```

### 4. Check Health

```bash
# Liveness probe
curl http://localhost:8080/q/health/live

# Readiness probe
curl http://localhost:8080/q/health/ready

# Metrics
curl http://localhost:8080/q/metrics
```

### 5. Scale Application

```bash
# Scale to 5 replicas
kubectl scale deployment cloud-native-app --replicas=5 -n cloud-native

# Check replicas
kubectl get pods -n cloud-native
```

### 6. Update Application

```bash
# Update image
kubectl set image deployment/cloud-native-app \
  cloud-native-app=cloud-native-app:2.0.0 \
  -n cloud-native

# Watch rollout
kubectl rollout status deployment/cloud-native-app -n cloud-native
```

### 7. Rollback

```bash
# Rollback to previous version
kubectl rollout undo deployment/cloud-native-app -n cloud-native

# Check history
kubectl rollout history deployment/cloud-native-app -n cloud-native
```

---

## Docker Compose (Local Testing)

```yaml
version: '3.8'

services:
  cloud-native-app:
    image: cloud-native-app:latest
    ports:
      - "8080:8080"
    environment:
      ENVIRONMENT: development
      QUARKUS_PROFILE: dev
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/q/health/live"]
      interval: 10s
      timeout: 3s
      retries: 3
      start_period: 5s
```

Run with:
```bash
docker-compose up
```

---

## Performance Comparison

### JVM vs Native

```
Metric              JVM         Native      Improvement
Startup Time        ~2.5s       ~0.016s     156x faster
Memory (RSS)        ~150 MB     ~12 MB      12x smaller
Image Size          ~250 MB     ~50 MB      5x smaller
First Response      Delayed     Instant     Much faster
Build Time          ~30s        ~2min       Slower
```

---

## Monitoring

### Prometheus Metrics

```bash
# Get metrics
curl http://localhost:8080/q/metrics

# Filter JVM metrics
curl http://localhost:8080/q/metrics | grep jvm_
```

### Kubernetes Monitoring

```bash
# Install Prometheus Operator (if not already installed)
kubectl apply -f https://github.com/prometheus-operator/prometheus-operator/releases/download/v0.68.0/bundle.yaml

# Apply ServiceMonitor
kubectl apply -f k8s/servicemonitor.yaml -n cloud-native
```

---

## Troubleshooting

### Pod not starting

```bash
# Check pod status
kubectl describe pod <pod-name> -n cloud-native

# View logs
kubectl logs <pod-name> -n cloud-native

# Check events
kubectl get events -n cloud-native
```

### Health check failing

```bash
# Check liveness
kubectl exec <pod-name> -n cloud-native -- curl localhost:8080/q/health/live

# Check readiness
kubectl exec <pod-name> -n cloud-native -- curl localhost:8080/q/health/ready
```

### High memory usage

```bash
# Check resource usage
kubectl top pods -n cloud-native

# Adjust limits in deployment.yaml
resources:
  limits:
    memory: "256Mi"
    cpu: "1000m"
```

---

## Best Practices

1. **Use native images** for production for better performance
2. **Set resource limits** to prevent resource exhaustion
3. **Configure health checks** for self-healing
4. **Use ConfigMaps** for configuration
5. **Use Secrets** for sensitive data
6. **Enable metrics** for monitoring
7. **Use rolling updates** for zero-downtime deployments
8. **Run as non-root** for security
9. **Use read-only filesystems** when possible
10. **Implement proper logging** for debugging

---

## Commands Reference

```bash
# Build
./mvnw clean package
./mvnw clean package -Dnative
docker build -t cloud-native-app:latest .

# Run
java -jar target/quarkus-app/quarkus-run.jar
docker run -p 8080:8080 cloud-native-app:latest
kubectl apply -f k8s/

# Test
curl http://localhost:8080/api/info
curl http://localhost:8080/q/health/live
curl http://localhost:8080/q/metrics

# Monitor
kubectl logs -f deployment/cloud-native-app
kubectl top pods
kubectl describe pod <pod-name>

# Scale
kubectl scale deployment cloud-native-app --replicas=5

# Update
kubectl set image deployment/cloud-native-app cloud-native-app=cloud-native-app:2.0.0

# Rollback
kubectl rollout undo deployment/cloud-native-app
```

---

<div align="center">

**Module 11 Complete! 🎉**

[← Previous Module](../10-Testing-Strategies) | [Next Module →](../12-Advanced-Topics)

</div>