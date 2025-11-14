# 🚀 Quarkus Learning Journey

<div align="center">

![Quarkus](https://img.shields.io/badge/Quarkus-4695EB?style=for-the-badge&logo=quarkus&logoColor=white)
![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Kubernetes](https://img.shields.io/badge/Kubernetes-326CE5?style=for-the-badge&logo=kubernetes&logoColor=white)

**A comprehensive, hands-on learning path for mastering Quarkus — the Supersonic Subatomic Java framework**

[Getting Started](#-getting-started) • [Learning Path](#-learning-path) • [Prerequisites](#-prerequisites) • [Resources](#-resources)

</div>

---

## 📖 About This Repository

Welcome to **Quarkus Learning Journey**! This repository is your complete guide to mastering Quarkus through practical, hands-on examples. Whether you're a Java developer looking to modernize your skills or exploring cloud-native frameworks, this structured learning path will take you from beginner to advanced.

### 🎯 What You'll Learn

- Building REST APIs with JAX-RS
- Database operations with Hibernate ORM and Panache
- Reactive programming with Mutiny
- Event-driven architecture with Kafka
- Security with JWT and OAuth2
- Native compilation with GraalVM
- Cloud deployment to Kubernetes
- And much more!

### 🌟 Why Quarkus?

```
┌─────────────────┬──────────────┬──────────────┬─────────────┐
│    Metric       │  Quarkus     │  Spring Boot │  Improvement│
├─────────────────┼──────────────┼──────────────┼─────────────┤
│ Startup Time    │   0.042s     │    9.5s      │   ~226x     │
│ Memory Usage    │   13 MB      │   136 MB     │   ~10x      │
│ Throughput      │   High       │   Medium     │   ~2-3x     │
│ First Response  │   Instant    │   Delayed    │   Much Better│
└─────────────────┴──────────────┴──────────────┴─────────────┘
```

---

## 🗺️ Learning Path

<div align="center">

```mermaid
graph TD
    A[🎯 Start Here] --> B[01: Introduction to Quarkus]
    B --> C[02: Quarkus Core]
    C --> D[03: Dependency Injection]
    D --> E[04: REST Services]
    E --> F[05: Persistence with Panache]
    F --> G[06: DevServices]
    G --> H{Choose Path}
    H -->|Reactive| I[07: Reactive Programming]
    H -->|Messaging| J[08: Messaging & Kafka]
    I --> K[09: Security]
    J --> K
    K --> L[10: Testing]
    L --> M[11: Cloud Native & GraalVM]
    M --> N[12: Advanced Topics]
    N --> O[🎓 Quarkus Master!]

    style A fill:#4CAF50,stroke:#333,stroke-width:4px,color:#fff
    style O fill:#FF9800,stroke:#333,stroke-width:4px,color:#fff
    style H fill:#2196F3,stroke:#333,stroke-width:2px,color:#fff
```

</div>

---

## 📚 Module Overview

### Foundation Modules

| Module | Topic | Difficulty | Duration |
|--------|-------|------------|----------|
| [**01**](./01-Introduction-to-Quarkus) | Introduction to Quarkus | 🟢 Beginner | 2 hours |
| [**02**](./02-Quarkus-Core) | Quarkus Core Concepts | 🟢 Beginner | 3 hours |
| [**03**](./03-Dependency-Injection) | Dependency Injection (CDI) | 🟢 Beginner | 2 hours |
| [**04**](./04-REST-Services) | REST Services with JAX-RS | 🟡 Intermediate | 4 hours |

### Data & DevOps Modules

| Module | Topic | Difficulty | Duration |
|--------|-------|------------|----------|
| [**05**](./05-Persistence-with-Hibernate-ORM-Panache) | Persistence with Panache | 🟡 Intermediate | 5 hours |
| [**06**](./06-Quarkus-DevServices) | DevServices & Testing | 🟡 Intermediate | 3 hours |

### Advanced Modules

| Module | Topic | Difficulty | Duration |
|--------|-------|------------|----------|
| [**07**](./07-Quarkus-Reactive) | Reactive Programming | 🔴 Advanced | 6 hours |
| [**08**](./08-Quarkus-Messaging) | Messaging & Kafka | 🔴 Advanced | 5 hours |
| [**09**](./09-Security) | Security & Authentication | 🔴 Advanced | 6 hours |
| [**10**](./10-Quarkus-Testing) | Advanced Testing | 🟡 Intermediate | 4 hours |

### Cloud Native Modules

| Module | Topic | Difficulty | Duration |
|--------|-------|------------|----------|
| [**11**](./11-Quarkus-Cloud-Native) | Cloud Native & GraalVM | 🔴 Advanced | 8 hours |
| [**12**](./12-Advanced-Topics) | Advanced Topics | 🔴 Advanced | 10+ hours |

**Total Learning Time:** ~58+ hours of hands-on practice

---

## 🛠️ Prerequisites

Before starting this journey, ensure you have:

### Required Knowledge
- ✅ Java 11+ fundamentals
- ✅ Basic understanding of REST APIs
- ✅ Familiarity with Maven or Gradle
- ✅ Basic command-line skills

### Software Requirements
- ☕ **Java JDK 17+** (LTS recommended)
- 📦 **Maven 3.8+** or Gradle 7+
- 🐳 **Docker Desktop** (for DevServices & containers)
- 🔧 **IDE**: IntelliJ IDEA, VS Code, or Eclipse
- 🌐 **Git** for version control

### Optional but Recommended
- 🐘 PostgreSQL knowledge
- 📬 Basic Kafka understanding
- ☸️ Kubernetes familiarity
- 🔒 Security concepts (JWT, OAuth2)

---

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/Quarkus-Learning-Journey.git
cd Quarkus-Learning-Journey
```

### 2. Install Quarkus CLI (Optional but Recommended)

**macOS/Linux:**
```bash
curl -Ls https://sh.jbang.dev | bash -s - trust add https://repo1.maven.org/maven2/io/quarkus/quarkus-cli/
curl -Ls https://sh.jbang.dev | bash -s - app install --fresh --force quarkus@quarkusio
```

**Windows (PowerShell):**
```powershell
iex "& { $(iwr https://ps.jbang.dev) } trust add https://repo1.maven.org/maven2/io/quarkus/quarkus-cli/"
iex "& { $(iwr https://ps.jbang.dev) } app install --fresh --force quarkus@quarkusio"
```

### 3. Verify Installation

```bash
java -version    # Should be 17+
mvn -version     # Should be 3.8+
docker --version # Should be 20+
quarkus version  # Should show latest Quarkus version
```

### 4. Start Learning!

Begin with [Module 01: Introduction to Quarkus](./01-Introduction-to-Quarkus)

---

## 📂 Repository Structure

```
Quarkus-Learning-Journey/
├── 📁 01-Introduction-to-Quarkus/
│   ├── README.md
│   ├── hello-quarkus/              # Sample project
│   ├── exercises.md
│   └── quiz.md
├── 📁 02-Quarkus-Core/
│   ├── README.md
│   ├── quarkus-config-demo/
│   └── exercises.md
├── 📁 03-Dependency-Injection/
├── 📁 04-REST-Services/
├── 📁 05-Persistence-with-Hibernate-ORM-Panache/
├── 📁 06-Quarkus-DevServices/
├── 📁 07-Quarkus-Reactive/
├── 📁 08-Quarkus-Messaging/
├── 📁 09-Security/
├── 📁 10-Quarkus-Testing/
├── 📁 11-Quarkus-Cloud-Native/
├── 📁 12-Advanced-Topics/
├── 📁 docs/
│   ├── architecture-diagrams/
│   ├── cheat-sheets/
│   └── best-practices.md
├── 📁 scripts/
│   ├── setup-docker.sh
│   ├── setup-postgres.sh
│   └── create-project.sh
├── 📁 quizzes/
│   └── quizzes.json
├── .gitignore
├── CONTRIBUTING.md
├── LICENSE
└── README.md
```

---

## 🎓 Learning Approach

Each module follows a consistent pedagogical structure:

```
1. 📖 Theory & Concepts
   ↓
2. 🔍 Code Walkthrough
   ↓
3. 💻 Hands-On Lab
   ↓
4. 🧩 Practical Challenge
   ↓
5. ✅ Quiz & Recap
```

### Module Components

- **README.md**: Comprehensive theory with diagrams
- **Sample Project**: Fully working code example
- **exercises.md**: Step-by-step practical exercises
- **quiz.md**: Test your knowledge
- **solution/**: Reference implementations

---

## 🏆 Challenges & Projects

Throughout this journey, you'll build:

1. **RESTful Task Manager API** (Modules 1-4)
2. **E-commerce Product Catalog** (Modules 5-6)
3. **Real-time Chat Application** (Modules 7-8)
4. **Secure Banking API** (Module 9)
5. **Cloud-Native Microservices** (Modules 11-12)

---

## 📊 Your Progress

Track your learning progress:

- [ ] Module 01: Introduction to Quarkus
- [ ] Module 02: Quarkus Core
- [ ] Module 03: Dependency Injection
- [ ] Module 04: REST Services
- [ ] Module 05: Persistence with Panache
- [ ] Module 06: DevServices
- [ ] Module 07: Reactive Programming
- [ ] Module 08: Messaging & Kafka
- [ ] Module 09: Security
- [ ] Module 10: Testing
- [ ] Module 11: Cloud Native
- [ ] Module 12: Advanced Topics

---

## 🌐 Additional Resources

### Official Documentation
- [Quarkus.io](https://quarkus.io) - Official website
- [Quarkus Guides](https://quarkus.io/guides/) - Comprehensive guides
- [Quarkus Extensions](https://quarkus.io/extensions/) - Available extensions

### Community
- [Quarkus GitHub](https://github.com/quarkusio/quarkus)
- [Quarkus Discussions](https://github.com/quarkusio/quarkus/discussions)
- [Stack Overflow](https://stackoverflow.com/questions/tagged/quarkus)
- [Quarkus Zulip Chat](https://quarkusio.zulipchat.com/)

### Video Tutorials
- [Quarkus YouTube Channel](https://www.youtube.com/@Quarkusio)
- [Red Hat Developers](https://www.youtube.com/@RedHatDevelopers)

---

## 🤝 Contributing

Contributions are welcome! Please read [CONTRIBUTING.md](./CONTRIBUTING.md) for details on our code of conduct and the process for submitting pull requests.

### Ways to Contribute
- 🐛 Report bugs
- 💡 Suggest new modules or improvements
- 📝 Improve documentation
- ✨ Add new examples
- 🌍 Translate content

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](./LICENSE) file for details.

---

## 🙏 Acknowledgments

- The amazing [Quarkus team](https://quarkus.io/community/) at Red Hat
- All contributors to this learning resource
- The Java and cloud-native community

---

<div align="center">

**Ready to become a Quarkus expert?**

[Start Your Journey →](./01-Introduction-to-Quarkus)

Made with ❤️ by the Quarkus Learning Community

⭐ Star this repo if you find it helpful!

</div>
