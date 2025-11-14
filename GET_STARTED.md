# 🚀 Quick Start Guide - Quarkus Learning Journey

Get up and running with the Quarkus Learning Journey in minutes!

---

## ⚡ Fast Track (5 Minutes)

### 1. Prerequisites Check

```bash
# Check Java version (need 17+)
java -version

# Check Maven (need 3.8+)
mvn -version

# Check Docker (optional but recommended)
docker --version
```

**Don't have these?** See [Detailed Setup](#detailed-setup) below.

### 2. Clone the Repository

```bash
git clone https://github.com/yourusername/Quarkus-Learning-Journey.git
cd Quarkus-Learning-Journey
```

### 3. Start Learning!

```bash
# Navigate to Module 01
cd 01-Introduction-to-Quarkus

# Open README.md and follow along
```

### 4. Create Your First App

```bash
# Go back to root
cd ..

# Run the project creation script
chmod +x scripts/create-project.sh
./scripts/create-project.sh
```

---

## 📦 Detailed Setup

### Step 1: Install Java 17+

#### macOS
```bash
# Using Homebrew
brew install openjdk@17

# Or download from
https://adoptium.net/
```

#### Windows
```powershell
# Download and install from
https://adoptium.net/
# Or use Chocolatey
choco install openjdk17
```

#### Linux
```bash
# Ubuntu/Debian
sudo apt install openjdk-17-jdk

# Fedora/RHEL
sudo dnf install java-17-openjdk-devel
```

**Verify:**
```bash
java -version
# Should show version 17 or higher
```

---

### Step 2: Install Maven 3.8+

#### macOS
```bash
brew install maven
```

#### Windows
```powershell
# Using Chocolatey
choco install maven

# Or download from
https://maven.apache.org/download.cgi
```

#### Linux
```bash
# Ubuntu/Debian
sudo apt install maven

# Fedora/RHEL
sudo dnf install maven
```

**Verify:**
```bash
mvn -version
# Should show version 3.8 or higher
```

---

### Step 3: Install Docker (Optional)

Docker is needed for:
- DevServices (auto-start databases)
- PostgreSQL setup
- Kafka setup
- Container deployment

#### macOS & Windows
Download Docker Desktop: https://www.docker.com/products/docker-desktop/

#### Linux
```bash
# Ubuntu/Debian
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# Start Docker
sudo systemctl start docker
sudo systemctl enable docker
```

**Verify:**
```bash
docker --version
docker run hello-world
```

---

### Step 4: Install Quarkus CLI (Optional but Recommended)

#### macOS/Linux
```bash
curl -Ls https://sh.jbang.dev | bash -s - trust add https://repo1.maven.org/maven2/io/quarkus/quarkus-cli/
curl -Ls https://sh.jbang.dev | bash -s - app install --fresh --force quarkus@quarkusio
```

#### Windows
```powershell
iex "& { $(iwr https://ps.jbang.dev) } trust add https://repo1.maven.org/maven2/io/quarkus/quarkus-cli/"
iex "& { $(iwr https://ps.jbang.dev) } app install --fresh --force quarkus@quarkusio"
```

**Verify:**
```bash
quarkus version
```

---

### Step 5: Choose Your IDE

#### IntelliJ IDEA (Recommended)
- Download: https://www.jetbrains.com/idea/
- Install Quarkus Tools plugin
- Import Maven projects automatically

#### VS Code
- Download: https://code.visualstudio.com/
- Install extensions:
  - Java Extension Pack
  - Quarkus Tools
  - REST Client

#### Eclipse
- Download: https://www.eclipse.org/downloads/
- Install "Red Hat CodeReady Studio" or Quarkus plugin

---

## 🎯 Learning Path Options

### Option 1: Guided Learning (Recommended for Beginners)

Follow the modules in order:

1. **Week 1-2:** Foundation (Modules 01-03)
   ```bash
   cd 01-Introduction-to-Quarkus
   # Read README.md
   # Complete exercises.md
   # Take quiz.md
   ```

2. **Week 3-4:** Building APIs (Modules 04-06)
3. **Week 5-6:** Reactive & Messaging (Modules 07-09)
4. **Week 7-8:** Cloud Native (Modules 10-12)

### Option 2: Fast Track (Experienced Developers)

Focus on key modules:
- Module 01: Introduction
- Module 04: REST Services
- Module 05: Persistence
- Module 07: Reactive
- Module 11: Cloud Native

### Option 3: Specific Topics

Jump directly to what you need:
- Need REST APIs? → Module 04
- Need Database? → Module 05
- Need Kafka? → Module 08
- Need Security? → Module 09
- Need Kubernetes? → Module 11

---

## 🛠️ Quick Setup Scripts

### Setup PostgreSQL

```bash
cd scripts
chmod +x setup-postgres.sh
./setup-postgres.sh
```

### Setup Kafka

```bash
cd scripts
chmod +x setup-kafka.sh
./setup-kafka.sh
```

### Create New Project

```bash
cd scripts
chmod +x create-project.sh
./create-project.sh
```

---

## 📚 Resources at Your Fingertips

### Cheat Sheets
```bash
# Quick reference guide
cat docs/cheat-sheets/quarkus-quick-reference.md
```

### Architecture Diagrams
```bash
# Visual guides
open docs/architecture-diagrams/quarkus-architecture.md
```

### Best Practices
```bash
# Production-ready tips
open docs/best-practices.md
```

---

## 🎓 First Steps After Setup

### 1. Hello World Example

```bash
# Create your first app
quarkus create app com.example:hello-quarkus --extension='rest'
cd hello-quarkus

# Start dev mode
./mvnw quarkus:dev
```

**Open browser:** http://localhost:8080/hello

### 2. Explore Dev UI

**Open:** http://localhost:8080/q/dev-ui

Features:
- Configuration editor
- Extension manager
- Continuous testing
- Health checks

### 3. Try Live Reload

1. Keep dev mode running
2. Edit `GreetingResource.java`
3. Change the message
4. Save file
5. Refresh browser - see changes instantly!

---

## 🐛 Troubleshooting

### Java Version Issues

```bash
# Check JAVA_HOME
echo $JAVA_HOME

# Set JAVA_HOME (macOS/Linux)
export JAVA_HOME=$(/usr/libexec/java_home -v 17)

# Set JAVA_HOME (Windows)
setx JAVA_HOME "C:\Program Files\Java\jdk-17"
```

### Port Already in Use

```bash
# Change default port in application.properties
quarkus.http.port=9090
```

### Maven Issues

```bash
# Clear Maven cache
rm -rf ~/.m2/repository

# Force update
./mvnw clean install -U
```

### Docker Issues

```bash
# Check Docker is running
docker ps

# Restart Docker Desktop (macOS/Windows)
# Or
sudo systemctl restart docker  # Linux
```

---

## 💡 Pro Tips

1. **Use Dev Mode Always**
   ```bash
   ./mvnw quarkus:dev
   ```
   Live reload saves tons of time!

2. **Keyboard Shortcuts in Dev Mode**
   - `r` - Run tests
   - `h` - Show help
   - `q` - Quit

3. **Dev UI is Your Friend**
   - Access at `/q/dev-ui`
   - View configuration
   - Manage extensions
   - See metrics

4. **Keep Multiple Terminals**
   - Terminal 1: Dev mode
   - Terminal 2: Database
   - Terminal 3: Testing/curl

5. **Bookmark These**
   - http://localhost:8080/q/dev-ui
   - http://localhost:8080/q/swagger-ui
   - http://localhost:8080/q/health

---

## 📞 Getting Help

### Documentation
- [Quarkus Official Docs](https://quarkus.io/guides/)
- [Module READMEs](./01-Introduction-to-Quarkus/README.md)
- [Cheat Sheets](./docs/cheat-sheets/)

### Community
- [Quarkus GitHub Discussions](https://github.com/quarkusio/quarkus/discussions)
- [Stack Overflow](https://stackoverflow.com/questions/tagged/quarkus)
- [Zulip Chat](https://quarkusio.zulipchat.com/)

### Issues
- [Report Issues](https://github.com/yourusername/Quarkus-Learning-Journey/issues)
- [Contributing Guide](./CONTRIBUTING.md)

---

## ✅ Verification Checklist

Before starting the learning journey, ensure:

- [ ] Java 17+ installed and working
- [ ] Maven 3.8+ installed and working
- [ ] Docker installed (optional)
- [ ] Quarkus CLI installed (optional)
- [ ] IDE configured with Java support
- [ ] Repository cloned successfully
- [ ] Can create and run a simple Quarkus app
- [ ] Can access Dev UI

---

## 🎉 Ready to Go!

You're all set! Start your learning journey:

```bash
cd 01-Introduction-to-Quarkus
cat README.md
```

---

<div align="center">

**Happy Learning! 🚀**

[⬅️ Back to README](./README.md) | [Start Module 01 →](./01-Introduction-to-Quarkus)

</div>
