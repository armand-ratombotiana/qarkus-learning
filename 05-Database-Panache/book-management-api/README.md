# Module 05: Database & Panache

Complete implementation demonstrating Hibernate ORM with Panache for simplified database access in Quarkus.

## 🎯 Learning Objectives

- Use Panache Active Record pattern for simplified persistence
- Implement Panache Repository pattern (alternative approach)
- Configure PostgreSQL database connection
- Use H2 in-memory database for testing
- Write transactional REST endpoints
- Create custom finder methods
- Understand JPA annotations and relationships
- Implement database schema generation

## 📦 Project Structure

```
book-management-api/
├── src/main/java/com/learning/
│   ├── entity/
│   │   ├── Book.java                    # Panache Active Record entity
│   │   └── Author.java                  # Traditional JPA entity
│   ├── repository/
│   │   └── AuthorRepository.java        # Panache Repository pattern
│   └── resource/
│       ├── BookResource.java            # REST API for Books
│       └── AuthorResource.java          # REST API for Authors
├── src/main/resources/
│   ├── application.properties           # PostgreSQL configuration
│   └── import.sql                       # Initial data
└── src/test/
    ├── java/com/learning/
    │   ├── BookResourceTest.java        # 15 tests
    │   └── AuthorResourceTest.java      # 7 tests
    └── resources/
        └── application.properties       # H2 test configuration
```

## 🚀 Quick Start

### Prerequisites

**Option 1: PostgreSQL Database**
```bash
# Start PostgreSQL with Docker
docker run --name postgres-quarkus -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=bookdb -p 5432:5432 -d postgres:16
```

**Option 2: Use H2 Database (for development)**
Update `application.properties`:
```properties
quarkus.datasource.db-kind=h2
quarkus.datasource.jdbc.url=jdbc:h2:mem:bookdb
```

### Build and Run

```bash
cd 05-Database-Panache/book-management-api

# Run in dev mode
mvnw.cmd quarkus:dev    # Windows
./mvnw quarkus:dev       # Linux/Mac

# Run tests (uses H2)
mvnw.cmd test           # Windows
./mvnw test              # Linux/Mac
```

### Access the API

- **API Base URL**: http://localhost:8080/api/books
- **Authors API**: http://localhost:8080/api/authors

## 📚 Key Concepts

### 1. Panache Active Record Pattern

The Active Record pattern puts persistence methods directly in the entity class.

```java
@Entity
public class Book extends PanacheEntity {

    public String title;
    public String author;
    public String isbn;

    // Custom finder methods
    public static Book findByIsbn(String isbn) {
        return find("isbn", isbn).firstResult();
    }

    public static List<Book> findByAuthor(String author) {
        return list("author", author);
    }

    public static List<Book> searchByTitle(String titlePart) {
        return list("LOWER(title) LIKE LOWER(?1)", "%" + titlePart + "%");
    }
}
```

**Benefits:**
- Less boilerplate code
- Methods directly on entity
- Simplified CRUD operations
- Built-in finder methods

**Usage:**
```java
// Create
Book book = new Book("Clean Code", "Robert C. Martin", "978-0132350884");
book.persist();

// Read
Book found = Book.findById(1L);
List<Book> all = Book.listAll();
Book byIsbn = Book.findByIsbn("978-0132350884");

// Update
book.title = "Clean Code Updated";
// Auto-saved in transaction

// Delete
book.delete();

// Count
long count = Book.count();
```

### 2. Panache Repository Pattern

The Repository pattern separates persistence logic into a dedicated repository class.

```java
@ApplicationScoped
public class AuthorRepository implements PanacheRepository<Author> {

    public Author findByEmail(String email) {
        return find("email", email).firstResult();
    }

    public List<Author> findByCountry(String country) {
        return list("country", country);
    }

    public List<Author> searchByName(String namePart) {
        return list("LOWER(name) LIKE LOWER(?1)", "%" + namePart + "%");
    }
}
```

**Benefits:**
- Separation of concerns
- Better for complex queries
- Easier to mock in tests
- More traditional approach

**Usage:**
```java
@Inject
AuthorRepository authorRepository;

// Create
Author author = new Author();
author.setName("Martin Fowler");
authorRepository.persist(author);

// Read
Author found = authorRepository.findById(1L);
List<Author> all = authorRepository.listAll();
Author byEmail = authorRepository.findByEmail("martin@fowler.com");

// Update (in transaction)
author.setCountry("UK");

// Delete
authorRepository.deleteById(1L);

// Count
long count = authorRepository.count();
```

### 3. Transactional Operations

All write operations require `@Transactional` annotation.

```java
@POST
@Transactional  // Required for persist/update/delete
public Response createBook(@Valid Book book) {
    book.persist();
    return Response.status(201).entity(book).build();
}

@PUT
@Path("/{id}")
@Transactional  // Required for modifications
public Response updateBook(@PathParam("id") Long id, Book updatedBook) {
    Book book = Book.findById(id);
    book.title = updatedBook.title;
    // Changes auto-saved at transaction end
    return Response.ok(book).build();
}

@DELETE
@Path("/{id}")
@Transactional  // Required for delete
public Response deleteBook(@PathParam("id") Long id) {
    Book book = Book.findById(id);
    book.delete();
    return Response.noContent().build();
}
```

### 4. JPA Annotations

```java
@Entity                                    // Marks as JPA entity
public class Book extends PanacheEntity {

    @NotBlank                              // Bean Validation
    @Size(min = 1, max = 200)
    @Column(nullable = false, length = 200)  // Database column
    public String title;

    @Pattern(regexp = "^978-\\d{10}$")
    @Column(unique = true, length = 17)    // Unique constraint
    public String isbn;

    @DecimalMin(value = "0.0", inclusive = false)
    @Column(precision = 10, scale = 2)     // Decimal precision
    public BigDecimal price;

    @Column(nullable = false)              // NOT NULL constraint
    public Boolean available = true;       // Default value
}
```

**Common Annotations:**
- `@Entity` - JPA entity
- `@Column` - Column definition
- `@Id` / `@GeneratedValue` - Primary key (handled by PanacheEntity)
- `@NotNull`, `@NotBlank`, `@Size` - Validation
- `@Pattern` - Regex validation
- `@Email` - Email validation

### 5. Database Configuration

**PostgreSQL (Production):**
```properties
quarkus.datasource.db-kind=postgresql
quarkus.datasource.username=postgres
quarkus.datasource.password=postgres
quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/bookdb

quarkus.hibernate-orm.database.generation=drop-and-create
quarkus.hibernate-orm.log.sql=true
quarkus.hibernate-orm.sql-load-script=import.sql
```

**H2 (Testing):**
```properties
quarkus.datasource.db-kind=h2
quarkus.datasource.jdbc.url=jdbc:h2:mem:testdb
quarkus.hibernate-orm.database.generation=drop-and-create
```

**Database Generation Strategies:**
- `drop-and-create` - Drop and recreate schema (dev/test)
- `update` - Update schema (be careful!)
- `create` - Create if not exists
- `validate` - Validate schema only
- `none` - No generation (production)

### 6. Custom Finder Methods

Panache provides flexible query methods:

```java
// Simple queries
find("title", "Clean Code")                    // WHERE title = ?
find("author = ?1", "Martin Fowler")           // Named parameter
find("available", true)                        // Boolean field

// LIKE queries
list("LOWER(title) LIKE LOWER(?1)", "%code%")  // Case-insensitive LIKE

// Range queries
list("publishedYear between ?1 and ?2", 1990, 2000)

// Multiple conditions
list("genre = ?1 AND available = ?2", "Programming", true)

// Ordering
list("ORDER BY publishedYear DESC")

// Counting
count("available", true)
```

### 7. Pagination and Sorting

```java
// Pagination
Book.findAll().page(0, 10).list()          // Page 0, size 10

// Sorting
Book.listAll(Sort.by("title").ascending())  // Sort by title ASC
Book.listAll(Sort.by("price").descending()) // Sort by price DESC
```

## 🧪 API Examples

### Books API

**Get all books:**
```bash
curl http://localhost:8080/api/books
```

**Get book by ID:**
```bash
curl http://localhost:8080/api/books/1
```

**Get book by ISBN:**
```bash
curl http://localhost:8080/api/books/isbn/978-0132350884
```

**Get books by author:**
```bash
curl http://localhost:8080/api/books/author/Robert%20C.%20Martin
```

**Search books by title:**
```bash
curl "http://localhost:8080/api/books/search?title=Clean"
```

**Get available books:**
```bash
curl http://localhost:8080/api/books/available
```

**Create a book:**
```bash
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Test Driven Development",
    "author": "Kent Beck",
    "isbn": "978-0321146533",
    "publishedYear": 2002,
    "genre": "Programming",
    "price": 39.99,
    "available": true
  }'
```

**Update a book:**
```bash
curl -X PUT http://localhost:8080/api/books/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Clean Code Updated",
    "author": "Robert C. Martin",
    "isbn": "978-0132350884",
    "publishedYear": 2008,
    "genre": "Programming",
    "price": 49.99,
    "available": true
  }'
```

**Update availability:**
```bash
curl -X PATCH "http://localhost:8080/api/books/1/availability?available=false"
```

**Delete a book:**
```bash
curl -X DELETE http://localhost:8080/api/books/1
```

### Authors API

**Create an author:**
```bash
curl -X POST http://localhost:8080/api/authors \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Martin Fowler",
    "email": "martin@fowler.com",
    "birthDate": "1963-12-18",
    "country": "UK",
    "biography": "Software developer and author"
  }'
```

**Get all authors:**
```bash
curl http://localhost:8080/api/authors
```

**Search authors:**
```bash
curl "http://localhost:8080/api/authors/search?name=Fowler"
```

## 🧪 Testing

The project includes **22 comprehensive tests**:

### BookResourceTest (15 tests)
- ✅ Get all books
- ✅ Get book by ID
- ✅ Get book by ISBN
- ✅ Get books by author
- ✅ Get books by genre
- ✅ Get available books
- ✅ Search books
- ✅ Get books by year range
- ✅ Count books
- ✅ Create book
- ✅ Create duplicate ISBN (conflict)
- ✅ Update book
- ✅ Update availability (PATCH)
- ✅ Delete book

### AuthorResourceTest (7 tests)
- ✅ Create author
- ✅ Get all authors
- ✅ Get author by ID
- ✅ Get author by email
- ✅ Search authors
- ✅ Update author
- ✅ Count authors

**Run tests:**
```bash
mvnw.cmd test
```

Tests automatically use H2 in-memory database configured in `src/test/resources/application.properties`.

## 🏗️ Architecture Patterns

### Active Record vs Repository

**Active Record** (Book entity):
```
BookResource → Book.findById()
              → Book.persist()
              → Book.delete()
```

**Repository** (Author entity):
```
AuthorResource → AuthorRepository → Author Entity
```

**When to use each:**
- **Active Record**: Simple CRUD, rapid prototyping
- **Repository**: Complex queries, better testability, separation of concerns

## 🔍 Key Features Demonstrated

1. **Two Panache Patterns**
   - Active Record (Book)
   - Repository (Author)

2. **Database Operations**
   - Create with `persist()`
   - Read with `findById()`, `listAll()`
   - Update (automatic in transaction)
   - Delete with `delete()`

3. **Custom Finders**
   - By field (`findByIsbn`)
   - By pattern (`searchByTitle`)
   - By range (`findByYearRange`)
   - Multiple conditions

4. **Transactional REST**
   - `@Transactional` on write operations
   - Automatic rollback on exceptions

5. **Dual Database Support**
   - PostgreSQL for development
   - H2 for testing

6. **Schema Management**
   - Auto-generation from entities
   - Initial data loading

## 📖 Learning Path

1. **Start with Book.java** - See Active Record pattern
2. **Explore BookResource.java** - REST endpoints with Panache
3. **Study Author.java** - Traditional JPA entity
4. **Review AuthorRepository.java** - Repository pattern
5. **Check AuthorResource.java** - Repository pattern usage
6. **Run the app** - See database in action
7. **Run tests** - H2 in-memory testing
8. **Try PostgreSQL** - Production database setup

## 🎓 Quiz

1. What's the difference between Active Record and Repository patterns?
2. Why is `@Transactional` required for write operations?
3. How does Panache simplify JPA development?
4. What database is used for tests and why?
5. How do you create a custom finder method?

## 🚀 Next Steps

- **Module 06**: DevServices for automatic database provisioning
- **Module 07**: Reactive Panache with Mutiny
- **Module 08**: Event-driven architecture with Kafka
- **Module 09**: Secure endpoints with JWT

## 📚 References

- [Quarkus Panache Guide](https://quarkus.io/guides/hibernate-orm-panache)
- [Panache Query Guide](https://quarkus.io/guides/hibernate-orm-panache#query-api)
- [Hibernate ORM Guide](https://quarkus.io/guides/hibernate-orm)
- [Transaction Guide](https://quarkus.io/guides/transaction)

---

**Module Status**: ✅ Complete - 22 tests, 2 entities, 2 patterns demonstrated

**Key Takeaway**: Panache simplifies persistence dramatically by reducing boilerplate code while maintaining full JPA functionality. Choose Active Record for simplicity or Repository for separation of concerns.
