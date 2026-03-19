# Spring Data JPA - 25 Interview Concepts Guide

This project demonstrates all 25 essential Spring Data JPA interview concepts with practical implementations.

## Quick Reference Table

| # | Concept | Key Annotation | File | Implementation |
|---|---------|-----------------|------|-----------------|
| 1 | JPA vs Spring Data JPA | - | - | Specification vs Framework |
| 2 | Entity Mapping | @Entity, @Table | User.java | Table mapping |
| 3 | Database Configuration | - | application.properties | Hibernate config |
| 4 | Primary Key | @Id, @GeneratedValue | User.java | Auto-increment ID |
| 5 | JpaRepository | extends JpaRepository | UserRepository | CRUD + Pagination |
| 6 | CrudRepository | extends CrudRepository | UserRepository | Basic CRUD operations |
| 7 | JPQL Queries | @Query | UserRepository | Database-agnostic queries |
| 8 | Native Queries | @Query(nativeQuery=true) | UserRepository | Raw SQL |
| 9 | JPQL vs SQL | - | UserRepository | Comparison examples |
| 10 | LAZY Loading | fetch = FetchType.LAZY | User.java | On-demand loading |
| 11 | OneToMany | @OneToMany | User.java | One-to-Many relationship |
| 12 | Pagination | Pageable, Page | UserService | Page-based results |
| 13 | Projections | interface-based | UserProjection.java | Selective columns |
| 14 | DTO Pattern | class-based | UserDTO.java | Data Transfer Object |
| 15 | Optimistic Locking | @Version | User.java | Concurrent updates |
| 16 | Bidirectional Mapping | mappedBy | Order.java | Bidirectional relationship |
| 17 | N+1 Query Problem | JOIN FETCH | UserRepository | Performance optimization |
| 18 | Cascading | cascade = CascadeType | User.java | Cascade operations |
| 19 | save() vs saveAndFlush() | - | UserService | Database write timing |
| 20 | Auditing | @Column(updatable=false) | User.java | Timestamp tracking |
| 21 | Derived Query Methods | Method naming | UserRepository | Spring-generated queries |
| 22 | Update Flow | fetch → modify → save | UserService | Entity update pattern |
| 23 | @Modifying Queries | @Modifying | UserRepository | Bulk operations |
| 24 | Spring Boot Simplification | @SpringBootApplication | EcommerceApplication.java | Auto-configuration |
| 25 | EntityManager | @PersistenceContext | - | Manual JPA operations |

---

## Detailed Concept Explanations

### Q1: JPA vs Spring Data JPA
- **JPA (Java Persistence API)**: Specification/interface for ORM
- **Spring Data JPA**: Framework that simplifies JPA usage
- **Advantage**: Less boilerplate, auto-generated CRUD methods, derived queries

```java
// JPA: You implement EntityManager operations
// Spring Data JPA: Extend JpaRepository for automatic implementation
public interface UserRepository extends JpaRepository<User, Long> {
    // Spring auto-generates SQL for these methods
}
```

---

### Q2: Entity Mapping
Maps Java objects to database tables

```java
@Entity              // Marks class as entity
@Table(name="users") // Maps to "users" table
public class User {
    // Class fields map to table columns
}
```

**Key Annotations:**
- `@Entity` - Registers class as entity
- `@Table` - Specifies table name
- `@Column` - Customizes column properties
- `@Transient` - Excludes field from mapping

---

### Q3: Database Configuration
Spring Boot auto-configures using application.properties

```properties
# H2 in-memory database
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=update  # Auto-create/update tables
```

**DDL Auto Options:**
- `create-drop` - Create on startup, drop on shutdown
- `create` - Create schema only
- `update` - Update existing schema (safe for development)
- `validate` - Validate without changes
- `none` - No automatic schema management

---

### Q4: Primary Key
Uniquely identifies each entity

```java
@Id                                    // Marks as primary key
@GeneratedValue(strategy = GenerationType.IDENTITY)  // Auto-increment
private Long id;
```

**Generation Strategies:**
- `IDENTITY` - Database auto-increment
- `SEQUENCE` - Database sequence
- `TABLE` - Table-based generation
- `UUID` - UUID generation

---

### Q5: JpaRepository
Provides complete CRUD + pagination + sorting

```java
public interface UserRepository extends JpaRepository<User, Long> {
    // Inherited methods:
    // save(), findById(), findAll(), delete(), etc.
}
```

**Provided Methods:**
- `save(T)` - Insert/Update
- `findById(ID)` - Find by primary key
- `findAll()` - Get all entities
- `delete(T)` - Delete entity
- `count()` - Total count
- `exists(ID)` - Check existence

---

### Q6: CrudRepository
Basic CRUD interface (parent of JpaRepository)

```java
public interface UserRepository extends CrudRepository<User, Long> {
    // Basic CRUD operations only
    // No pagination or batch operations
}
```

**Key Difference:** JpaRepository adds pagination, batch operations, and flushing

---

### Q7: JPQL Queries
Java Persistence Query Language - database agnostic

```java
@Query("SELECT u FROM User u WHERE u.email = :email")
Optional<User> findByEmailJpql(@Param("email") String email);

// SELECT FROM ENTITY (not table name)
// Uses object properties (u.email, not column name)
```

**JPQL Features:**
- References entity names, not table names
- Uses entity properties, not column names
- Database-independent
- Type-safe (compile-time checking)

---

### Q8: Native Queries
Raw SQL - database specific

```java
@Query(value = "SELECT * FROM users WHERE email = :email", nativeQuery = true)
Optional<User> findByEmailNative(@Param("email") String email);

// Direct SQL query
// References actual table and column names
```

**When to Use Native:**
- Complex SQL with database-specific features
- Performance tuning
- Legacy database schemas
- Advanced SQL functions

---

### Q9: JPQL vs SQL

| Aspect | JPQL | SQL |
|--------|------|-----|
| Syntax | SELECT u FROM User u | SELECT * FROM users |
| References | Entity names & properties | Table & column names |
| Database | Portable | Database-specific |
| Complexity | Simple | Advanced features |
| Maintenance | Easier with entity changes | Harder with schema changes |

**Example Comparison:**
```java
// JPQL
@Query("SELECT u FROM User u WHERE u.email = ?1")

// SQL
@Query(value = "SELECT * FROM users WHERE email = ?1", nativeQuery = true)
```

---

### Q10: LAZY vs EAGER Loading

**LAZY Loading (Default for collections):**
- Load data only when accessed
- Reduced initial query time
- May cause N+1 problem
- Use `@OneToMany(fetch = FetchType.LAZY)`

```java
@OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
private List<Order> orders;  // Loaded when accessed

User user = userRepository.findById(1L).get();
// Orders NOT loaded yet
List<Order> orders = user.getOrders();  // NOW loaded - separate query
```

**EAGER Loading:**
- Load related data immediately
- Extra query cost upfront
- Prevents N+1 problem
- Use `@OneToMany(fetch = FetchType.EAGER)`

```java
@ManyToOne(fetch = FetchType.EAGER)
private User user;  // Always loaded with Order

Order order = orderRepository.findById(1L).get();
// User is already loaded
```

---

### Q11: OneToMany Relationship
One parent has many children

```java
@Entity
public class User {
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Order> orders;  // One user → many orders
}

@Entity
public class Order {
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;  // Many orders → one user
}
```

**Key Configuration:**
- `mappedBy = "user"` - Specifies the foreign key field in Order
- `cascade = CascadeType.ALL` - Deleting user deletes all orders
- `orphanRemoval = true` - Removing order from collection deletes it

---

### Q12: Pagination
Divide results into pages

```java
Pageable pageable = PageRequest.of(0, 5, Sort.by("name").ascending());
Page<User> page = userRepository.findAll(pageable);

// page.getContent()     - List of users
// page.getNumber()      - Current page number
// page.getSize()        - Page size
// page.getTotalPages()  - Total page count
// page.hasNext()        - Has more pages
// page.getTotalElements() - Total entity count
```

**Benefits:**
- Memory efficient
- Faster load times
- Better UX
- Built-in sorting support

---

### Q13: Projections
Fetch only specific columns

```java
public interface UserProjection {
    Long getId();
    String getName();
    String getEmail();
}
```

**Benefits:**
- Reduced database load
- Faster queries
- Less network bandwidth
- Only necessary fields

**Usage:**
```java
@Query("SELECT u.id, u.name, u.email FROM User u")
List<UserProjection> findAllProjections();
```

---

### Q14: DTO Pattern
Data Transfer Object - separate API from internal model

```java
public class UserDTO {
    private String name;
    private String email;
    private int orderCount;
    // No ID, no timestamps for external API
}

// In service:
public UserDTO convertToDTO(User user) {
    UserDTO dto = new UserDTO();
    dto.setName(user.getName());
    dto.setEmail(user.getEmail());
    dto.setOrderCount(user.getOrders().size());
    return dto;
}
```

**Benefits:**
- API contract separation
- Selective field exposure
- Transformation logic
- API versioning support

---

### Q15: Optimistic Locking
Prevent concurrent update conflicts

```java
@Entity
public class User {
    @Version
    private Long version;  // Auto-incremented on each update
}

// Thread 1: Loads user (version = 1)
// Thread 2: Loads user (version = 1)
// Thread 1: Saves user (version = 2)
// Thread 2: Tries save → OptimisticLockException (version mismatch)
```

**How It Works:**
1. Version field automatically increases on each update
2. When saving, JPA checks version matches
3. If version changed externally, exception thrown
4. Application handles conflict

**Use Cases:**
- High-concurrency environments
- Long transactions
- Preventing lost updates

---

### Q16: Bidirectional Mapping
Both sides can access relationship

```java
// User side:
@OneToMany(mappedBy = "user")
private List<Order> orders;

// Order side:
@ManyToOne
@JoinColumn(name = "user_id")
private User user;

// Access from both sides:
User user = userRepository.findById(1L).get();
List<Order> orders = user.getOrders();  // From user

Order order = orderRepository.findById(1L).get();
User owner = order.getUser();  // From order
```

**Key Points:**
- `mappedBy` - Specifies inverse side
- Only one side owns the foreign key
- Both sides can navigate the relationship

---

### Q17: N+1 Query Problem
Fetching one entity causes N additional queries

**Problem:**
```java
List<User> users = userRepository.findAll();  // 1 query
for (User user : users) {
    List<Order> orders = user.getOrders();    // N queries (one per user)
}
// Total: 1 + N queries
```

**Solution - JOIN FETCH:**
```java
@Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.orders")
List<User> findAllWithOrders();

// Single query with JOIN, returns users with their orders
```

**Why JOIN FETCH:**
- Combines data in single query
- Avoids lazy loading triggers
- Improves performance significantly
- Use DISTINCT to avoid duplicates

---

### Q18: Cascading Operations
Automatically propagate operations to related entities

```java
@OneToMany(
    cascade = CascadeType.ALL,  // All operations cascade
    mappedBy = "user"
)
private List<Order> orders;
```

**Cascade Types:**
- `ALL` - All operations (PERSIST, MERGE, REMOVE, REFRESH, DETACH)
- `PERSIST` - Save parent → save children
- `MERGE` - Update parent → update children
- `REMOVE` - Delete parent → delete children
- `REFRESH` - Refresh parent → refresh children
- `DETACH` - Detach parent → detach children

**Example:**
```java
User user = new User("John", "john@email.com");
Order order = new Order(user, 100.0);
user.setOrders(Arrays.asList(order));

userRepository.save(user);  // Saves user AND order (cascaded)
userRepository.delete(user);  // Deletes user AND orders (cascaded)
```

---

### Q19: save() vs saveAndFlush()

**save():**
```java
public User saveUser(User user) {
    return userRepository.save(user);
    // Queued for database write
    // Actual write happens at transaction end or flush
    // ID might not be available immediately
}
```

**saveAndFlush():**
```java
public User saveUserAndFlush(User user) {
    return userRepository.saveAndFlush(user);
    // Immediately writes to database
    // ID available right away
    // Useful when you need ID before transaction ends
}
```

**Key Differences:**
| Aspect | save() | saveAndFlush() |
|--------|--------|----------------|
| Timing | Deferred (transaction end) | Immediate |
| Performance | Better (batch writes) | Slower (immediate I/O) |
| ID Availability | After transaction | Immediately |
| Use Case | Normal operations | Need ID immediately |

---

### Q20: Auditing
Track creation and modification

```java
@Entity
public class User {
    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
}
```

**Lifecycle Callbacks:**
- `@PrePersist` - Before insert
- `@PostPersist` - After insert
- `@PreUpdate` - Before update
- `@PostUpdate` - After update
- `@PreRemove` - Before delete
- `@PostRemove` - After delete

**Spring Data Auditing (Advanced):**
```java
@EnableJpaAuditing

@Entity
public class User {
    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @CreatedBy
    private String createdBy;

    @LastModifiedBy
    private String modifiedBy;
}
```

---

### Q21: Derived Query Methods
Spring auto-generates queries from method names

```java
// Spring generates: SELECT * FROM users WHERE name = ?
List<User> findByName(String name);

// Spring generates: SELECT * FROM users WHERE name = ? AND email = ?
Optional<User> findByEmailAndName(String email, String name);

// Spring generates: SELECT * FROM users WHERE name LIKE ?
List<User> findByNameContaining(String name);

// Spring generates: SELECT * FROM users ORDER BY name DESC
List<User> findByOrderByNameDesc();

// Spring generates: SELECT * FROM users WHERE id > ?
List<User> findByIdGreaterThan(Long id);
```

**Derived Query Keywords:**
- `findBy` - SELECT
- `countBy` - COUNT
- `deleteBy` - DELETE
- `And`, `Or` - WHERE conditions
- `Like` - LIKE operator
- `GreaterThan`, `LessThan` - Comparison
- `Between` - BETWEEN range
- `OrderBy` - ORDER BY

---

### Q22: Update Flow
Standard entity update pattern

```java
// Step 1: Fetch entity
Optional<User> existingUser = userRepository.findById(1L);

// Step 2: Modify properties
if (existingUser.isPresent()) {
    User user = existingUser.get();
    user.setEmail("newemail@example.com");
    user.setName("New Name");

    // Step 3: Save (JPA detects changes automatically)
    userRepository.save(user);
}

// JPA dirty-checking automatically generates UPDATE query
```

**Alternative - Direct Update with @Modifying:**
```java
@Modifying
@Query("UPDATE User u SET u.email = :email WHERE u.id = :id")
void updateEmailById(@Param("email") String email, @Param("id") Long id);

// Executes UPDATE directly without fetching entity
// Better for bulk updates
```

---

### Q23: @Modifying Queries
Bulk INSERT, UPDATE, DELETE operations

```java
// UPDATE Example
@Modifying
@Query("UPDATE User u SET u.email = :email WHERE u.id = :id")
void updateEmailById(@Param("email") String email, @Param("id") Long id);

// DELETE Example
@Modifying
@Query("DELETE FROM User u WHERE u.email = :email")
int deleteByEmail(@Param("email") String email);

// BULK UPDATE Example
@Modifying
@Query("UPDATE User u SET u.email = :newEmail WHERE u.name LIKE %:pattern%")
int updateEmailByNamePattern(@Param("newEmail") String newEmail, 
                            @Param("pattern") String pattern);
```

**Important Notes:**
- `@Modifying` required for non-SELECT queries
- Use `@Transactional` at service/controller level
- Return type indicates affected rows (int/long)
- Better performance for bulk operations

---

### Q24: Spring Boot Simplification
Spring Boot eliminates configuration boilerplate

```java
@SpringBootApplication  // Enables everything
public class EcommerceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EcommerceApplication.class, args);
    }
}

// Automatically:
// ✓ Creates EntityManager
// ✓ Configures DataSource
// ✓ Initializes Hibernate
// ✓ Creates connection pool
// ✓ Enables component scanning
// ✓ Loads application.properties
```

**What @SpringBootApplication Does:**
- `@Configuration` - Enables bean configuration
- `@ComponentScan` - Scans for components
- `@EnableAutoConfiguration` - Auto-configures Spring

**Before Spring Boot:** Required 50+ lines of XML configuration

---

### Q25: EntityManager
Manual JPA operations

```java
@Service
public class UserService {
    @PersistenceContext
    private EntityManager entityManager;

    public void customOperation() {
        // Persist (insert)
        User user = new User("John", "john@email.com");
        entityManager.persist(user);

        // Merge (update)
        User detachedUser = userRepository.findById(1L).get();
        User managedUser = entityManager.merge(detachedUser);

        // Find (select)
        User found = entityManager.find(User.class, 1L);

        // Remove (delete)
        entityManager.remove(managedUser);

        // Query native
        List<User> users = entityManager
            .createNativeQuery("SELECT * FROM users")
            .getResultList();

        // Flush (write to DB)
        entityManager.flush();

        // Clear (clear cache)
        entityManager.clear();
    }
}
```

**Key Methods:**
- `persist(T)` - Insert new entity
- `merge(T)` - Update detached entity
- `find(Class, ID)` - Find by primary key
- `remove(T)` - Delete entity
- `createQuery(String)` - JPQL query
- `createNativeQuery(String)` - SQL query
- `flush()` - Write to database
- `clear()` - Clear persistence context

**When to Use EntityManager:**
- Custom bulk operations
- Complex queries
- Performance optimization
- Direct control over persistence

---

## API Endpoints Reference

### Create Users
```bash
# Single user
POST /api/users
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@email.com"
}

# Multiple users
POST /api/users/batch
Content-Type: application/json

[
  {"name": "User1", "email": "user1@email.com"},
  {"name": "User2", "email": "user2@email.com"}
]
```

### Read Users
```bash
# All users (paginated)
GET /api/users?page=0&size=5

# As DTOs
GET /api/users/dto?page=0&size=5

# By ID
GET /api/users/{id}

# With orders (avoid N+1)
GET /api/users/{id}/with-orders

# All with orders
GET /api/users/with-orders/all

# Search by name
GET /api/users/search/name?name=John

# Search name containing
GET /api/users/search/name-contains?nameFragment=oh

# Find by email
GET /api/users/search/email?email=john@email.com

# Paginated search
GET /api/users/search/paginated?name=John&page=0&size=5
```

### Update Users
```bash
# Full update
PUT /api/users/{id}
Content-Type: application/json

{"name": "New Name", "email": "new@email.com"}

# Update email only
PATCH /api/users/{id}/email?newEmail=newemail@email.com

# Bulk email update
PATCH /api/users/bulk/email?namePattern=John&newEmail=john.new@email.com
```

### Delete Users
```bash
# Delete by ID
DELETE /api/users/{id}

# Delete by email
DELETE /api/users/by-email?email=john@email.com
```

### Utility
```bash
# Total user count
GET /api/users/count

# Check if exists
GET /api/users/{id}/exists
```

---

## Testing Guide

### Start Application
```bash
mvn spring-boot:run
```

### Access H2 Console
```
http://localhost:8080/h2-console
```

### Example Requests

**1. Create a User (Demonstrate Q19: save)**
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","email":"john@example.com"}'
```

**2. Get Paginated Users (Demonstrate Q12)**
```bash
curl http://localhost:8080/api/users?page=0&size=5
```

**3. Search by Name (Demonstrate Q21: Derived Query)**
```bash
curl http://localhost:8080/api/users/search/name?name=John
```

**4. Get User with Orders (Demonstrate Q17: JOIN FETCH)**
```bash
curl http://localhost:8080/api/users/1/with-orders
```

**5. Update Email (Demonstrate Q23: @Modifying)**
```bash
curl -X PATCH http://localhost:8080/api/users/1/email?newEmail=newemail@example.com
```

---

## Key Takeaways

1. **JPA is a specification**, Spring Data JPA simplifies its usage
2. **Entities map to tables**, reducing ORM complexity
3. **JpaRepository provides CRUD** + advanced features automatically
4. **JPQL is portable**, SQL is powerful but database-specific
5. **Lazy loading prevents unnecessary queries** but can cause N+1 problem
6. **Pagination handles large datasets** efficiently
7. **Projections optimize queries** by fetching only needed columns
8. **DTOs separate API** from internal data model
9. **Optimistic locking prevents concurrent conflicts**
10. **Cascading simplifies relationship management**
11. **save() vs saveAndFlush()** - timing matters
12. **Auditing tracks changes** automatically
13. **Derived query methods reduce boilerplate** significantly
14. **Update flow - fetch, modify, save** - leverages dirty checking
15. **@Modifying enables bulk operations** efficiently
16. **Spring Boot eliminates configuration** boilerplate
17. **EntityManager gives manual control** when needed

---

## Further Learning

- **Official Documentation**: https://spring.io/projects/spring-data-jpa
- **Hibernate Documentation**: https://hibernate.org/orm/documentation/
- **JPA Specification**: https://jakarta.ee/specifications/persistence/
- **H2 Database**: http://www.h2database.com/

---

**Project Version**: 1.0.0  
**Java Version**: 25  
**Spring Boot Version**: 4.0.0  
**Last Updated**: 2026-03-18

