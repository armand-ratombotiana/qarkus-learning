# 🤝 Contributing to Quarkus Learning Journey

First off, thank you for considering contributing to the Quarkus Learning Journey! It's people like you that make this learning resource better for everyone.

## 📋 Table of Contents

- [Code of Conduct](#code-of-conduct)
- [How Can I Contribute?](#how-can-i-contribute)
- [Style Guidelines](#style-guidelines)
- [Getting Started](#getting-started)
- [Pull Request Process](#pull-request-process)

---

## 📜 Code of Conduct

This project and everyone participating in it is governed by our Code of Conduct. By participating, you are expected to uphold this code. Please report unacceptable behavior to the project maintainers.

### Our Standards

**Positive behavior includes:**
- Using welcoming and inclusive language
- Being respectful of differing viewpoints
- Gracefully accepting constructive criticism
- Focusing on what is best for the community
- Showing empathy towards other community members

**Unacceptable behavior includes:**
- Trolling, insulting/derogatory comments, and personal attacks
- Public or private harassment
- Publishing others' private information without permission
- Other conduct which could reasonably be considered inappropriate

---

## 🎯 How Can I Contribute?

### 1. Reporting Issues

#### Bugs in Code Examples
- Use the GitHub issue tracker
- Include the module number
- Provide code snippets showing the issue
- Include error messages
- Specify your environment (OS, Java version, Quarkus version)

#### Documentation Issues
- Typos, grammatical errors
- Unclear explanations
- Missing information
- Broken links

#### Enhancement Suggestions
- New module ideas
- Additional exercises
- Improved explanations
- Better examples

**Issue Template:**
```markdown
**Module:** [Module number and name]
**Type:** [Bug/Enhancement/Documentation]
**Description:** [Clear description]
**Expected behavior:** [What should happen]
**Actual behavior:** [What actually happens]
**Environment:**
- OS: [e.g., Windows 11, macOS 13, Ubuntu 22.04]
- Java: [e.g., OpenJDK 17]
- Quarkus: [e.g., 3.15.1]
```

### 2. Suggesting New Content

We welcome suggestions for:
- New modules or sub-topics
- Additional examples
- Real-world use cases
- Integration guides
- Best practices

**Submit a proposal issue with:**
- Topic description
- Learning objectives
- Target audience (beginner/intermediate/advanced)
- Estimated time to complete
- Outline of content

### 3. Improving Documentation

Documentation improvements are always welcome:
- Fix typos and grammar
- Clarify confusing explanations
- Add diagrams or illustrations
- Improve code examples
- Add more detailed explanations

### 4. Adding Code Examples

Contributing working code examples:
- Must be tested and working
- Should follow project coding standards
- Include comments explaining key concepts
- Provide clear instructions to run
- Include dependencies in `pom.xml`

### 5. Creating Exercises

New exercises should:
- Match the module's difficulty level
- Build on concepts taught in that module
- Include clear objectives
- Provide step-by-step instructions
- Include solution code (in `solution/` folder)

---

## 📝 Style Guidelines

### Markdown Files

**Formatting:**
- Use ATX-style headers (`#` prefix)
- Include emojis for visual appeal (but don't overuse)
- Use code blocks with language specifiers
- Add blank lines between sections
- Use tables for comparisons

**Example:**
```markdown
## 🎯 Section Title

Brief introduction paragraph.

### Subsection

Content here with **bold** and *italic* where appropriate.

```java
// Code example
public class Example {
    // Comments explaining the code
}
```

**Key points:**
- Use bullet points
- Keep them concise
- One idea per point
```

### Code Style

**Java Code:**
- Follow standard Java conventions
- Use meaningful variable names
- Add comments for complex logic
- Keep methods focused and small
- Use modern Java features (Java 17+)

```java
// Good example
@Path("/users")
public class UserResource {

    @Inject
    UserService userService;

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getUserById(@PathParam("id") Long id) {
        return userService.findById(id)
            .map(user -> Response.ok(user).build())
            .orElse(Response.status(Status.NOT_FOUND).build());
    }
}
```

**Configuration Files:**
- Use clear property names
- Add comments explaining non-obvious settings
- Group related properties

```properties
# Database configuration
quarkus.datasource.db-kind=postgresql
quarkus.datasource.username=quarkus
quarkus.datasource.password=quarkus
quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/mydb

# Hibernate ORM
quarkus.hibernate-orm.database.generation=drop-and-create
quarkus.hibernate-orm.log.sql=true
```

### Module Structure

Each module should follow this structure:

```
XX-Module-Name/
├── README.md              # Main content
├── exercises.md           # Hands-on exercises
├── quiz.md               # Knowledge check
├── example-project/      # Working code example
│   ├── src/
│   ├── pom.xml
│   └── README.md
└── solution/             # Exercise solutions
    └── [exercise-name]/
```

### README.md Template

```markdown
# 🎯 Module XX: Module Name

> **Brief, compelling tagline**

## 📋 Module Overview

**Duration:** X hours
**Difficulty:** 🟢/🟡/🔴 Level
**Prerequisites:** Previous modules

### What You'll Learn
- ✅ Topic 1
- ✅ Topic 2
- ✅ Topic 3

---

## 🎓 Theory

[Detailed explanation with diagrams]

---

## 💻 Hands-On

[Step-by-step practical examples]

---

## 🧪 Practical Lab

[Guided exercises]

---

## 🧩 Challenge

[Optional challenge project]

---

## 🎯 Key Takeaways

✅ **Summary point 1**
✅ **Summary point 2**

---

## 🔗 Additional Resources

- [Link 1](URL)
- [Link 2](URL)

---

## ➡️ Next Steps

[Next Module: XX-Module-Name](../XX-Module-Name)

---

<div align="center">

[⬅️ Previous Module](../XX-Previous) | [Back to Main](../README.md) | [Next Module ➡️](../XX-Next)

</div>
```

---

## 🚀 Getting Started

### Setting Up Your Development Environment

1. **Fork the repository**
   ```bash
   # Click "Fork" on GitHub
   ```

2. **Clone your fork**
   ```bash
   git clone https://github.com/YOUR-USERNAME/Quarkus-Learning-Journey.git
   cd Quarkus-Learning-Journey
   ```

3. **Create a branch**
   ```bash
   git checkout -b feature/your-feature-name
   # or
   git checkout -b fix/your-bug-fix
   ```

4. **Make your changes**
   - Edit files
   - Add new content
   - Test code examples

5. **Test your changes**
   - Ensure all code examples compile and run
   - Check markdown rendering (use VS Code preview)
   - Verify links work

6. **Commit your changes**
   ```bash
   git add .
   git commit -m "Add: brief description of your changes"
   ```

   **Commit message prefixes:**
   - `Add:` - New content or features
   - `Fix:` - Bug fixes
   - `Update:` - Updates to existing content
   - `Docs:` - Documentation changes
   - `Style:` - Formatting changes

7. **Push to your fork**
   ```bash
   git push origin feature/your-feature-name
   ```

8. **Create a Pull Request**
   - Go to GitHub
   - Click "New Pull Request"
   - Fill in the template

---

## 🔄 Pull Request Process

### Before Submitting

- [ ] I have tested all code examples
- [ ] I have checked for typos and grammar
- [ ] I have followed the style guidelines
- [ ] My changes are focused and coherent
- [ ] I have updated relevant documentation
- [ ] All links are working

### PR Description Template

```markdown
## Description
[Brief description of changes]

## Type of Change
- [ ] Bug fix
- [ ] New content
- [ ] Documentation update
- [ ] Enhancement

## Module Affected
[Module number and name, or "General"]

## Testing
[How you tested your changes]

## Screenshots (if applicable)
[Add screenshots of rendered markdown or running code]

## Checklist
- [ ] Code examples tested
- [ ] Documentation updated
- [ ] Style guidelines followed
```

### Review Process

1. Maintainer will review within 7 days
2. Feedback may be provided
3. Make requested changes
4. Once approved, PR will be merged
5. Your contribution will be acknowledged

---

## 🎨 Content Guidelines

### Pedagogical Principles

**Progressive Complexity:**
- Start with simple concepts
- Build gradually
- Reference previous modules
- Preview upcoming topics

**Hands-On Learning:**
- Every concept needs an example
- Provide working code
- Include exercises
- Offer challenges

**Clear Explanations:**
- Use diagrams where helpful
- Provide analogies
- Explain the "why" not just the "how"
- Include real-world use cases

**Consistent Structure:**
- Follow module template
- Use consistent terminology
- Maintain same difficulty indicators
- Keep navigation links

### Quality Standards

**Code Quality:**
- ✅ Compiles without errors
- ✅ Follows best practices
- ✅ Includes proper error handling
- ✅ Has meaningful comments
- ✅ Uses latest Quarkus features

**Documentation Quality:**
- ✅ Clear and concise
- ✅ Grammatically correct
- ✅ Well-formatted
- ✅ Includes examples
- ✅ Has working links

---

## 🏆 Recognition

Contributors will be:
- Listed in the project README
- Credited in release notes
- Mentioned in relevant modules
- Acknowledged on social media (with permission)

---

## 📞 Getting Help

Need help contributing? Reach out:

- **GitHub Discussions:** Ask questions
- **Issues:** Report problems
- **Maintainer Contact:** [Contact info]

---

## 📄 License

By contributing, you agree that your contributions will be licensed under the MIT License.

---

<div align="center">

**Thank you for making Quarkus Learning Journey better! 🎉**

[⬅️ Back to README](./README.md)

</div>
