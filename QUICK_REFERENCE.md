# Quick Reference Guide - Spring Data JPA 25 Concepts

## 🎯 At a Glance

This is a quick reference guide for the 25 Spring Data JPA concepts implemented in this project. Use this for fast lookup during development or interviews.

---

## Q1: JPA vs Spring Data JPA
**JPA** = Specification (interface)  
**Spring Data JPA** = Framework (implementation simplifier)  
**Benefit**: Less boilerplate, auto-generated queries

---

## Q2: Entity Mapping
```java
@Entity
@Table(name = "users")
public class User {
    // Maps Java object to database table
}
```
**Key**: @Entity registers class, @Table specifies table name

---

## Q3: Database Configuration
```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=update
```
**DDL Options**: create-drop, create, update, validate, none

---

## Q4: Primary Key
```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
```
**Strategies**: IDENTITY, SEQUENCE, TABLE, UUID

---

## Q5: JpaRepository
```java
public interface UserRepository extends JpaRepository<User, Long> {
    // Auto provides: save, findById, findAll, delete, count, etc.
}
```
**Includes**: CRUD + Pagination + Batch operations

---

## Q6: CrudRepository
```java
public interface UserRepository extends CrudRepository<User, Long> {
    // Only basic CRUD operations
}
```
**Parent of JpaRepository** - JpaRepository extends this

---

## Q7: JPQL Queries
```java
@Query("SELECT u FROM User u WHERE u.email = :email")
Optional<User> findByEmailJpql(@Param("email") String email);
```
**Key**: References entity names, not table names
**Portable**: Database independent

---

## Q8: Native Queries
```java
@Query(value = "SELECT * FROM users WHERE email = :email", nativeQuery = true)
Optional<User> findByEmailNative(@Param("email") String email);
```
**Key**: Raw SQL, database specific
**Use**: Complex queries, performance tuning

---

## Q9: JPQL vs SQL Comparison

| Feature | JPQL | SQL |
|---------|------|-----|
| Entity Reference | ✅ Entity names | ❌ Table names |
| Database | Independent | Specific |
| Maintenance | Easier | Harder |
| Complexity | Simple | Advanced |

---

## Q10: LAZY Loading
```java
@OneToMany(fetch = FetchType.LAZY)  // Load on demand
private List<Order> orders;
```
**Benefit**: Faster queries initially  
**Risk**: N+1 problem  
**Default**: Collections use LAZY by default

---

## Q11: OneToMany Relationship
```java
// Parent side
@OneToMany(mappedBy = "user")
private List<Order> orders;

// Child side
@ManyToOne
@JoinColumn(name = "user_id")
private User user;
```
**One User → Many Orders**

---

## Q12: Pagination
```java
Pageable pageable = PageRequest.of(page, size, Sort.by("name"));
Page<User> page = userRepository.findAll(pageable);

// Access: page.getContent(), page.getNumber(), page.getTotalPages()
```
**Benefits**: Memory efficient, faster, better UX

---

## Q13: Projections
```java
public interface UserProjection {
    Long getId();
    String getName();
    String getEmail();
}
```
**Benefit**: Fetch only needed columns
**Performance**: Reduced data transfer

---

## Q14: DTO Pattern
```java
public class UserDTO {
    private String name;
    private String email;
    private int orderCount;
}
```
**Use**: Separate API responses from internal models
**Benefit**: API contract independence

---

## Q15: Optimistic Locking
```java
@Entity
public class User {
    @Version
    private Long version;  // Auto-incremented on updates
}
```
**How**: Version field checked on save
**Conflict**: OptimisticLockException if version mismatch
**Use**: High-concurrency environments

---

## Q16: Bidirectional Mapping
```java
// User side: owns relationship
@OneToMany(mappedBy = "user")
private List<Order> orders;

// Order side: refers to User
@ManyToOne
@JoinColumn(name = "user_id")
private User user;
```
**Key**: mappedBy indicates inverse side
**Access**: Both sides can navigate relationship

---

## Q17: N+1 Query Problem & Solution
**Problem**:
```
1 query for users
+ N queries (one per user for orders)
= Total N+1 queries ❌
```

**Solution - JOIN FETCH**:
```java
@Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.orders")
List<User> findAllWithOrders();
// Single query with JOIN ✅
```

---

## Q18: Cascading Operations
```java
@OneToMany(cascade = CascadeType.ALL)  // Cascade all operations
private List<Order> orders;
```
**Cascade Types**:
- `ALL` - All operations
- `PERSIST` - Save parent → save children
- `MERGE` - Update parent → update children
- `REMOVE` - Delete parent → delete children
- `REFRESH` - Refresh parent → refresh children

---

## Q19: save() vs saveAndFlush()

| Method | Timing | ID Available | Use Case |
|--------|--------|--------------|----------|
| save() | Deferred | After transaction | Normal |
| saveAndFlush() | Immediate | Right away | Need ID now |

```java
userRepository.save(user);           // Q19: Deferred
userRepository.saveAndFlush(user);   // Q19: Immediate
userRepository.saveAll(users);       // Batch
```

---

## Q20: Auditing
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
}
```
**Lifecycle Callbacks**: @PrePersist, @PostPersist, @PreUpdate, @PostUpdate, @PreRemove, @PostRemove

---

## Q21: Derived Query Methods
```java
List<User> findByName(String name);                    // =
Optional<User> findByEmail(String email);              // =
List<User> findByNameContaining(String name);          // LIKE
Optional<User> findByEmailAndName(String email, String name);  // AND
List<User> findByIdGreaterThan(Long id);              // >
List<User> findByOrderByNameDesc();                    // ORDER BY DESC
```
**Spring generates SQL from method name automatically**

---

## Q22: Update Flow
```java
// Step 1: Fetch
User user = userRepository.findById(1L).get();

// Step 2: Modify
user.setEmail("newemail@example.com");

// Step 3: Save (dirty checking auto-detects changes)
userRepository.save(user);
```
**Key**: Dirty checking automatically generates UPDATE query

---

## Q23: @Modifying Queries
```java
@Modifying
@Query("UPDATE User u SET u.email = :email WHERE u.id = :id")
void updateEmailById(@Param("email") String email, @Param("id") Long id);

@Modifying
@Query("DELETE FROM User u WHERE u.email = :email")
int deleteByEmail(@Param("email") String email);
```
**Required**: @Modifying for non-SELECT queries
**Better for**: Bulk operations (no fetching)
**Return**: Number of affected rows (int/long)

---

## Q24: Spring Boot Simplification
```java
@SpringBootApplication
public class EcommerceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EcommerceApplication.class, args);
    }
}
```
**Auto-configures**:
- EntityManager
- DataSource
- Hibernate
- Connection pooling
- Component scanning
- Properties loading

---

## Q25: EntityManager (Manual Operations)
```java
@PersistenceContext
private EntityManager entityManager;

// Manual operations
entityManager.persist(user);              // Insert
entityManager.merge(user);                // Update
entityManager.find(User.class, 1L);      // Find
entityManager.remove(user);               // Delete
entityManager.createQuery("...").getResultList();  // Query
entityManager.flush();                    // Write to DB
entityManager.clear();                    // Clear cache
```
**When**: Custom bulk operations, direct control

---

## 🔥 Key Patterns

### Pattern: Create & Save
```java
User user = new User("John", "john@email.com");
userRepository.save(user);  // Uses Q19
```

### Pattern: Find with Relationships
```java
User user = userRepository.findByIdWithOrders(1L).get();  // Uses Q17 JOIN FETCH
```

### Pattern: Paginate & Sort
```java
Page<User> page = userRepository.findAll(
    PageRequest.of(0, 5, Sort.by("name").ascending())
);  // Uses Q12
```

### Pattern: Search
```java
List<User> users = userRepository.findByNameContaining("John");  // Uses Q21
```

### Pattern: Update
```java
User user = userRepository.findById(1L).get();
user.setEmail("new@email.com");
userRepository.save(user);  // Uses Q22
```

### Pattern: Bulk Update
```java
userRepository.updateEmailById("new@email.com", 1L);  // Uses Q23
```

### Pattern: DTO Response
```java
UserDTO dto = userService.convertToDTO(user);  // Uses Q14
```

---

## 📡 API Quick Reference

```bash
# Create
POST /api/users                    # Q19: save()
POST /api/users/flush              # Q19: saveAndFlush()
POST /api/users/batch              # Q19: saveAll()

# Read
GET /api/users                     # Q12: Pagination
GET /api/users/dto                 # Q14: DTO
GET /api/users/{id}
GET /api/users/{id}/with-orders    # Q17: JOIN FETCH
GET /api/users/search/name?name=X  # Q21: Derived query
GET /api/users/search/email-jpql   # Q7: JPQL
GET /api/users/search/email-native # Q8: Native SQL

# Update
PUT /api/users/{id}                # Q22: Update flow
PATCH /api/users/{id}/email        # Q23: @Modifying

# Delete
DELETE /api/users/{id}
DELETE /api/users/by-email         # Q23: @Modifying
```

---

## ⚡ Performance Tips

1. **Use Pagination** (Q12) for large datasets
2. **Prevent N+1** (Q17) with JOIN FETCH
3. **Use Projections** (Q13) to fetch only needed columns
4. **Batch Operations** (Q19) instead of individual saves
5. **Lazy Loading** (Q10) by default for collections
6. **Optimistic Locking** (Q15) for concurrency
7. **DTOs** (Q14) to reduce serialization overhead

---

## 🎓 Interview Prep Checklist

- [ ] Understand JPA vs Spring Data JPA (Q1)
- [ ] Know Entity mapping annotations (Q2, Q4)
- [ ] Can explain JpaRepository (Q5, Q6)
- [ ] Differentiate JPQL vs SQL (Q7, Q8, Q9)
- [ ] Explain Lazy vs Eager loading (Q10)
- [ ] Define relationships OneToMany (Q11)
- [ ] Implement pagination (Q12)
- [ ] Use projections for optimization (Q13)
- [ ] Create DTOs for APIs (Q14)
- [ ] Handle concurrency with @Version (Q15)
- [ ] Set up bidirectional mappings (Q16)
- [ ] Solve N+1 with JOIN FETCH (Q17)
- [ ] Configure cascading (Q18)
- [ ] Distinguish save() vs saveAndFlush() (Q19)
- [ ] Add audit fields (Q20)
- [ ] Write derived queries (Q21)
- [ ] Perform updates correctly (Q22)
- [ ] Use @Modifying for bulk ops (Q23)
- [ ] Know Spring Boot magic (Q24)
- [ ] Understand EntityManager (Q25)

---

## 📚 Study Resources in Project

1. **README.md** - Main documentation
2. **SPRING_DATA_JPA_CONCEPTS.md** - Detailed guide (all 25 Q&As)
3. **PROJECT_UPDATE_SUMMARY.md** - What was updated
4. **Code Comments** - Q# references in all files
5. **API Testing** - cURL examples included

---

## 🚀 Next Steps

1. Run the application: `mvn spring-boot:run`
2. Test endpoints with cURL/Postman
3. Check H2 console: `http://localhost:8080/h2-console`
4. Read SPRING_DATA_JPA_CONCEPTS.md for deep dives
5. Review code with Q# references
6. Practice with modifications

---

**Created**: March 18, 2026  
**Project**: Spring Data JPA E-Commerce Demo  
**All 25 Concepts**: ✅ Covered  
**Status**: Ready for Interview Prep & Learning

Good luck! 🎓🚀

