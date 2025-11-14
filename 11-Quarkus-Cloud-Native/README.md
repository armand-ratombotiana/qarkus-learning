# ☁️ Module 11: Cloud Native Deployment with GraalVM

> **Deploy lightning-fast native applications to Kubernetes**

## 📋 Module Overview

**Duration:** 8 hours
**Difficulty:** 🔴 Advanced
**Prerequisites:** Modules 01-10 completed

### What You'll Learn
- ✅ GraalVM native image compilation
- ✅ Docker containerization
- ✅ Multi-stage Docker builds
- ✅ Kubernetes deployment
- ✅ ConfigMaps and Secrets
- ✅ Health checks and readiness probes
- ✅ Horizontal scaling

---

## 🎓 JVM vs Native

```
┌─────────────────┬──────────────┬────────────────┐
│    Metric       │  JVM Mode    │  Native Image  │
├─────────────────┼──────────────┼────────────────┤
│ Startup Time    │   ~2.5s      │    ~0.016s     │
│ Memory (RSS)    │   ~150 MB    │    ~12 MB      │
│ Image Size      │   ~250 MB    │    ~50 MB      │
│ First Response  │   Delayed    │    Instant     │
│ Build Time      │   Fast       │    Slower      │
└─────────────────┴──────────────┴────────────────┘
```

---

## 💻 Native Image Compilation

### 1. Build Native Executable

**Requirements:**
- GraalVM or Mandrel
- Native image tool
- C development tools (gcc, etc.)

**Build:**
```bash
# Using Docker (recommended)
./mvnw package -Dnative -Dquarkus.native.container-build=true

# Local build (requires GraalVM)
./mvnw package -Dnative
```

**Run:**
```bash
./target/*-runner
```

### 2. Native Configuration

**application.properties:**
```properties
# Native image settings
quarkus.native.additional-build-args=\
  -H:ResourceConfigurationFiles=resources-config.json,\
  -H:ReflectionConfigurationFiles=reflect-config.json

# Optimize for size
quarkus.native.enable-all-security-services=false
quarkus.native.enable-http-url-handler=true
```

---

## 🐳 Docker Containerization

### 1. JVM Dockerfile

**Dockerfile.jvm:**
```dockerfile
FROM registry.access.redhat.com/ubi8/openjdk-17:latest

ENV LANG='en_US.UTF-8' LANGUAGE='en_US:en'

COPY --chown=185 target/quarkus-app/lib/ /deployments/lib/
COPY --chown=185 target/quarkus-app/*.jar /deployments/
COPY --chown=185 target/quarkus-app/app/ /deployments/app/
COPY --chown=185 target/quarkus-app/quarkus/ /deployments/quarkus/

EXPOSE 8080
USER 185

ENTRYPOINT [ "java", "-jar", "/deployments/quarkus-run.jar" ]
```

### 2. Native Dockerfile

**Dockerfile.native:**
```dockerfile
FROM quay.io/quarkus/quarkus-micro-image:2.0

WORKDIR /work/
COPY --chown=1001 target/*-runner /work/application

EXPOSE 8080
USER 1001

ENTRYPOINT ["./application", "-Dquarkus.http.host=0.0.0.0"]
```

### 3. Multi-Stage Build

**Dockerfile.multistage:**
```dockerfile
## Stage 1: Build
FROM quay.io/quarkus/ubi-quarkus-mandrel-builder-image:jdk-21 AS build

COPY --chown=quarkus:quarkus mvnw /code/mvnw
COPY --chown=quarkus:quarkus .mvn /code/.mvn
COPY --chown=quarkus:quarkus pom.xml /code/
COPY --chown=quarkus:quarkus src /code/src

USER quarkus
WORKDIR /code
RUN ./mvnw package -Dnative -DskipTests

## Stage 2: Runtime
FROM quay.io/quarkus/quarkus-micro-image:2.0

WORKDIR /work/
COPY --from=build --chown=1001 /code/target/*-runner /work/application

EXPOSE 8080
USER 1001

ENTRYPOINT ["./application", "-Dquarkus.http.host=0.0.0.0"]
```

### 4. Build and Run

```bash
# Build image
docker build -f src/main/docker/Dockerfile.native \
  -t my-app:1.0 .

# Run container
docker run -i --rm -p 8080:8080 my-app:1.0

# Test
curl http://localhost:8080/hello
```

---

## ☸️ Kubernetes Deployment

### 1. Add Kubernetes Extension

```bash
quarkus ext add kubernetes
```

### 2. Deployment Manifest

**kubernetes.yml:**
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: my-quarkus-app
  labels:
    app: my-quarkus-app
spec:
  replicas: 3
  selector:
    matchLabels:
      app: my-quarkus-app
  template:
    metadata:
      labels:
        app: my-quarkus-app
    spec:
      containers:
      - name: my-quarkus-app
        image: my-quarkus-app:1.0
        imagePullPolicy: IfNotPresent
        ports:
        - containerPort: 8080
          name: http
          protocol: TCP
        resources:
          requests:
            memory: "64Mi"
            cpu: "250m"
          limits:
            memory: "128Mi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /q/health/live
            port: 8080
            scheme: HTTP
          initialDelaySeconds: 5
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /q/health/ready
            port: 8080
            scheme: HTTP
          initialDelaySeconds: 5
          periodSeconds: 10
---
apiVersion: v1
kind: Service
metadata:
  name: my-quarkus-app
spec:
  selector:
    app: my-quarkus-app
  ports:
    - protocol: TCP
      port: 80
      targetPort: 8080
  type: LoadBalancer
```

### 3. ConfigMaps

```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: app-config
data:
  application.properties: |
    app.name=My App
    app.version=1.0.0
    quarkus.log.level=INFO
```

**Use in Deployment:**
```yaml
containers:
- name: my-quarkus-app
  volumeMounts:
  - name: config
    mountPath: /deployments/config
volumes:
- name: config
  configMap:
    name: app-config
```

### 4. Secrets

```bash
# Create secret
kubectl create secret generic db-secret \
  --from-literal=username=admin \
  --from-literal=password=secret123
```

**Use in Deployment:**
```yaml
containers:
- name: my-quarkus-app
  env:
  - name: DATABASE_USERNAME
    valueFrom:
      secretKeyRef:
        name: db-secret
        key: username
  - name: DATABASE_PASSWORD
    valueFrom:
      secretKeyRef:
        name: db-secret
        key: password
```

### 5. Deploy to Kubernetes

```bash
# Build and push image
docker build -t myregistry/my-app:1.0 .
docker push myregistry/my-app:1.0

# Apply manifests
kubectl apply -f target/kubernetes/kubernetes.yml

# Check status
kubectl get pods
kubectl get services

# View logs
kubectl logs -f deployment/my-quarkus-app

# Scale
kubectl scale deployment my-quarkus-app --replicas=5
```

---

## 🔍 Health Checks

```java
@Liveness
@ApplicationScoped
public class LivenessCheck implements HealthCheck {
    @Override
    public HealthCheckResponse call() {
        return HealthCheckResponse.up("Application is running");
    }
}

@Readiness
@ApplicationScoped
public class ReadinessCheck implements HealthCheck {
    @Inject
    DataSource dataSource;

    @Override
    public HealthCheckResponse call() {
        try (Connection conn = dataSource.getConnection()) {
            return HealthCheckResponse.up("Database connected");
        } catch (SQLException e) {
            return HealthCheckResponse.down("Database unavailable");
        }
    }
}
```

---

## 📊 Monitoring

**Add Extensions:**
```bash
quarkus ext add micrometer-registry-prometheus
```

**Expose Metrics:**
```properties
quarkus.micrometer.export.prometheus.enabled=true
```

**Prometheus ServiceMonitor:**
```yaml
apiVersion: monitoring.coreos.com/v1
kind: ServiceMonitor
metadata:
  name: my-app-metrics
spec:
  selector:
    matchLabels:
      app: my-quarkus-app
  endpoints:
  - port: http
    path: /q/metrics
```

---

## 🎯 Key Takeaways

✅ **Native images** start in milliseconds
✅ **Docker** containerizes applications
✅ **Kubernetes** orchestrates containers
✅ **ConfigMaps/Secrets** manage configuration
✅ **Health checks** enable self-healing
✅ **Horizontal scaling** handles load

---

<div align="center">

[⬅️ Previous](../10-Quarkus-Testing) | [Main](../README.md) | [Next ➡️](../12-Advanced-Topics)

</div>
