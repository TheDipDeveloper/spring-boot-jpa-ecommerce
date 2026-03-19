# Spring Data JPA E-Commerce Demo Project 🚀

A comprehensive Spring Boot 4 + Java 25 project demonstrating **25 essential Spring Data JPA interview concepts** with a real-world e-commerce application.

---

## 📋 Table of Contents

1. [Project Overview](#project-overview)
2. [25 Interview Concepts](#25-interview-concepts)
3. [Architecture](#architecture)
4. [Installation & Setup](#installation--setup)
5. [Running the Application](#running-the-application)
6. [API Endpoints](#api-endpoints)
7. [Testing Guide](#testing-guide)
8. [Key Features](#key-features)
9. [File Structure](#file-structure)
10. [Learning Resources](#learning-resources)

---

## 📚 Project Overview

This project is designed to help developers prepare for Spring Data JPA interviews by providing **practical implementations** of all 25 core concepts in a single cohesive application.

### What You'll Learn
✅ Entity mapping and relationships  
✅ CRUD operations and repositories  
✅ JPQL vs Native SQL queries  
✅ Pagination and sorting  
✅ DTOs and Projections  
✅ Optimistic locking  
✅ Cascading operations  
✅ N+1 query problems and solutions  
✅ Derived query methods  
✅ Update flows and bulk operations  
✅ Spring Boot auto-configuration  
✅ EntityManager manual operations  

---

## 🎯 25 Interview Concepts

| # | Concept | Status | File |
|---|---------|--------|------|
| 1 | JPA vs Spring Data JPA | ✅ | Documentation |
| 2 | Entity Mapping | ✅ | User.java, Order.java |
| 3 | Database Configuration | ✅ | application.properties |
| 4 | Primary Key (@Id) | ✅ | User.java |
| 5 | JpaRepository | ✅ | UserRepository.java |
| 6 | CrudRepository | ✅ | UserRepository.java |
| 7 | JPQL Queries | ✅ | UserRepository.java |
| 8 | Native Queries | ✅ | UserRepository.java |
| 9 | JPQL vs SQL | ✅ | UserRepository.java |
| 10 | LAZY Loading | ✅ | User.java |
| 11 | OneToMany Relationship | ✅ | User.java, Order.java |
| 12 | Pagination & Sorting | ✅ | UserService.java, UserController.java |
| 13 | Projections | ✅ | UserProjection.java |
| 14 | DTO Pattern | ✅ | UserDTO.java |
| 15 | Optimistic Locking | ✅ | User.java (@Version) |
| 16 | Bidirectional Mapping | ✅ | User.java, Order.java |
| 17 | N+1 Query Problem & Solution | ✅ | UserRepository.java (JOIN FETCH) |
| 18 | Cascading Operations | ✅ | User.java (cascade=CascadeType.ALL) |
| 19 | save() vs saveAndFlush() | ✅ | UserService.java |
| 20 | Auditing & Timestamps | ✅ | User.java (@PreUpdate, @PrePersist) |
| 21 | Derived Query Methods | ✅ | UserRepository.java (findByName, findByEmail) |
| 22 | Update Flow | ✅ | UserService.java (updateUser method) |
| 23 | @Modifying Queries | ✅ | UserRepository.java (updateEmailById) |
| 24 | Spring Boot Simplification | ✅ | EcommerceApplication.java |
| 25 | EntityManager | ✅ | Documentation with examples |

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────┐
│              REST Controller Layer                   │
│            (UserController.java)                     │
│  Handles HTTP requests and responses                │
└─────────────────────────────────────────────────────┘
                        ↓
┌─────────────────────────────────────────────────────┐
│              Service/Business Layer                  │
│            (UserService.java)                        │
│  Business logic, pagination, DTOs                   │
└─────────────────────────────────────────────────────┘
                        ↓
┌─────────────────────────────────────────────────────┐
│          Repository/Data Access Layer                │
│         (UserRepository.java)                        │
│  CRUD, queries, pagination, derived methods         │
└─────────────────────────────────────────────────────┘
                        ↓
┌─────────────────────────────────────────────────────┐
│           Entity/Domain Model Layer                  │
│        (User.java, Order.java)                       │
│  JPA annotations, relationships, validation         │
└─────────────────────────────────────────────────────┘
                        ↓
┌─────────────────────────────────────────────────────┐
│              Spring Data JPA/Hibernate               │
│     (ORM Framework - Auto-configured)                │
└─────────────────────────────────────────────────────┘
                        ↓
┌─────────────────────────────────────────────────────┐
│           Database (H2 In-Memory)                    │
│         (Easily switch to MySQL/PostgreSQL)         │
└─────────────────────────────────────────────────────┘
```

---

## 💻 Installation & Setup

### Prerequisites
- **Java 25+**
- **Maven 3.8+**
- **Git**
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

### Clone Repository
```bash
git clone https://github.com/TheDipDeveloper/spring-boot-jpa-ecommerce.git
cd spring-boot-jpa-ecommerce
```

### Build Project
```bash
mvn clean install
```

### Dependencies
The project uses:
- **Spring Boot 4.0.0**
- **Spring Data JPA**
- **Hibernate ORM**
- **H2 Database** (In-memory)
- **Jakarta Persistence API**

---

## 🚀 Running the Application

### Start with Maven
```bash
mvn spring-boot:run
```

### Start with IDE
1. Open `EcommerceApplication.java`
2. Click "Run" or press `Ctrl+F5`

### Application runs at
```
http://localhost:8080
```

### Access H2 Console
```
http://localhost:8080/h2-console

JDBC URL: jdbc:h2:mem:testdb
Username: sa
Password: (leave blank)
```

---

## 📡 API Endpoints

### Base URL
```
http://localhost:8080/api/users
```

### Create Operations

#### Create Single User
```http
POST /api/users
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com"
}
```

#### Create and Flush Immediately
```http
POST /api/users/flush
Content-Type: application/json

{
  "name": "Jane Doe",
  "email": "jane@example.com"
}
```

#### Create Multiple Users
```http
POST /api/users/batch
Content-Type: application/json

[
  {"name": "User1", "email": "user1@example.com"},
  {"name": "User2", "email": "user2@example.com"}
]
```

### Read Operations

#### Get All Users (Paginated)
```http
GET /api/users?page=0&size=5
```

#### Get Users as DTOs
```http
GET /api/users/dto?page=0&size=5
```

#### Get User by ID
```http
GET /api/users/{id}
```

#### Get User with Orders (Avoid N+1)
```http
GET /api/users/{id}/with-orders
```

#### Get All Users with Orders
```http
GET /api/users/with-orders/all
```

#### Search by Exact Name
```http
GET /api/users/search/name?name=John
```

#### Search by Name Containing
```http
GET /api/users/search/name-contains?nameFragment=oh
```

#### Find by Email
```http
GET /api/users/search/email?email=john@example.com
```

#### Find by Email (JPQL)
```http
GET /api/users/search/email-jpql?email=john@example.com
```

#### Find by Email (Native SQL)
```http
GET /api/users/search/email-native?email=john@example.com
```

#### Search with Pagination
```http
GET /api/users/search/paginated?name=John&page=0&size=5
```

#### Get Total User Count
```http
GET /api/users/count
```

#### Check if User Exists
```http
GET /api/users/{id}/exists
```

### Update Operations

#### Full Update
```http
PUT /api/users/{id}
Content-Type: application/json

{
  "name": "Updated Name",
  "email": "updated@example.com"
}
```

#### Partial Update - Email Only
```http
PATCH /api/users/{id}/email?newEmail=newemail@example.com
```

#### Bulk Update Email by Name Pattern
```http
PATCH /api/users/bulk/email?namePattern=John&newEmail=john.new@example.com
```

### Delete Operations

#### Delete by ID
```http
DELETE /api/users/{id}
```

#### Delete by Email
```http
DELETE /api/users/by-email?email=john@example.com
```

---

## 🧪 Testing Guide

### 1. Using cURL

#### Create a User
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","email":"john@example.com"}'
```

#### Get All Users
```bash
curl http://localhost:8080/api/users
```

#### Get Paginated Users
```bash
curl "http://localhost:8080/api/users?page=0&size=5"
```

#### Search by Name
```bash
curl "http://localhost:8080/api/users/search/name?name=John"
```

#### Update Email
```bash
curl -X PATCH "http://localhost:8080/api/users/1/email?newEmail=newemail@example.com"
```

### 2. Using Postman

1. Import collection (optional - create manual requests)
2. Create folder "E-Commerce API"
3. Add requests for each endpoint
4. Test with different parameters

### 3. Using IntelliJ HTTP Client

Create `requests.http` file:
```http
### Get all users
GET http://localhost:8080/api/users?page=0&size=5

### Create user
POST http://localhost:8080/api/users
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com"
}

### Search by name
GET http://localhost:8080/api/users/search/name?name=John

### Update email
PATCH http://localhost:8080/api/users/1/email?newEmail=newemail@example.com

### Delete user
DELETE http://localhost:8080/api/users/1
```

---

## ✨ Key Features

### 1. **Complete CRUD Operations**
- Create, Read, Update, Delete users
- Batch operations
- Soft and hard deletes

### 2. **Advanced Querying**
- Derived query methods
- JPQL queries
- Native SQL queries
- Search with pagination

### 3. **Relationship Management**
- OneToMany relationships
- Bidirectional mapping
- Cascade operations
- Orphan removal

### 4. **Performance Optimization**
- Pagination and sorting
- Lazy loading configuration
- JOIN FETCH for N+1 prevention
- Projections for selective columns

### 5. **Data Transfer**
- DTO pattern for API responses
- Projections for database queries
- Type-safe conversions

### 6. **Concurrency Handling**
- Optimistic locking with @Version
- Automatic conflict detection

### 7. **Audit Trail**
- Creation timestamps
- Update timestamps
- Version tracking

### 8. **Spring Boot Integration**
- Auto-configuration
- Embedded H2 database
- Transaction management
- Component scanning

---

## 📁 File Structure

```
spring-boot-jpa-ecommerce/
├── pom.xml                          # Maven configuration
├── README.md                        # This file
├── SPRING_DATA_JPA_CONCEPTS.md     # Detailed concept guide (25 Q&As)
│
└── src/
    └── main/
        ├── java/com/dipdeveloper/ecommerce/
        │   ├── EcommerceApplication.java          # Q24: Entry point
        │   │
        │   ├── entity/
        │   │   ├── User.java                      # Q2, Q4, Q10, Q11, Q15, Q18, Q20
        │   │   └── Order.java                     # Q9, Q11, Q16, Q17
        │   │
        │   ├── repository/
        │   │   └── UserRepository.java            # Q5, Q6, Q7, Q8, Q21, Q23
        │   │
        │   ├── service/
        │   │   └── UserService.java               # Q12, Q14, Q19, Q22, Q25
        │   │
        │   ├── controller/
        │   │   └── UserController.java            # Q24, REST endpoints
        │   │
        │   ├── dto/
        │   │   └── UserDTO.java                   # Q14: Data Transfer Object
        │   │
        │   └── projection/
        │       └── UserProjection.java            # Q13: Database projections
        │
        └── resources/
            └── application.properties             # Q3, Q24: Configuration
```

---

## 📖 Learning Resources

### In This Project
- **SPRING_DATA_JPA_CONCEPTS.md** - Complete 25-question guide with examples
- **Code Comments** - Inline explanations with question references
- **API Endpoints** - Real-world examples of each concept

### External Resources
- [Official Spring Data JPA Documentation](https://spring.io/projects/spring-data-jpa)
- [Hibernate ORM Guide](https://hibernate.org/orm/documentation/)
- [Jakarta Persistence API Specification](https://jakarta.ee/specifications/persistence/)
- [H2 Database](http://www.h2database.com/)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)

---

## 🔄 Common Development Workflows

### Workflow 1: Query Development

1. Start with **Derived Query Methods** (Q21)
2. If complex, switch to **JPQL** (Q7)
3. If database-specific, use **Native SQL** (Q8)
4. If bulk operation, use **@Modifying** (Q23)
5. If performance issue, add **JOIN FETCH** (Q17)

### Workflow 2: Entity Relationship Development

1. Define **OneToMany/ManyToOne** (Q11)
2. Add **bidirectional mapping** (Q16)
3. Configure **cascading** (Q18)
4. Set **fetch type** (Q10)
5. Add **projections** (Q13) for optimization

### Workflow 3: API Development

1. Create **Entity** (Q2, Q4)
2. Create **Repository** (Q5, Q6)
3. Create **Service** with **DTOs** (Q14, Q19, Q22)
4. Create **Controller** endpoints (Q24)
5. Test with cURL or Postman

---

## 🐛 Troubleshooting

### Issue: Connection Refused
**Solution:** Ensure application is running on port 8080

### Issue: H2 Console Not Accessible
**Solution:** Check `spring.h2.console.enabled=true` in application.properties

### Issue: LazyInitializationException
**Solution:** Use `@Transactional` or **JOIN FETCH** (Q17) to load relationships

### Issue: Optimistic Lock Exception
**Solution:** Handle version conflict in update flow (Q15)

### Issue: N+1 Query Problem
**Solution:** Use **JOIN FETCH** (Q17) or **Projections** (Q13)

---

## 🚀 Next Steps

1. **Read** SPRING_DATA_JPA_CONCEPTS.md for detailed explanations
2. **Run** the application and test API endpoints
3. **Modify** entities to practice relationships
4. **Add** new queries to UserRepository
5. **Build** a mini project using these concepts
6. **Interview Prep** - Review Q1-Q25 with code examples

---

## 📝 Notes

- **H2 Database** resets on application restart (in-memory)
- For production, switch database to **MySQL/PostgreSQL**
- **SQL Logging** enabled in dev (check console)
- **Transactions** managed by Spring automatically

---

## 📞 Support

For issues or questions:
1. Check SPRING_DATA_JPA_CONCEPTS.md
2. Review code comments
3. Test with provided API endpoints
4. Refer to official Spring documentation

---

## 📄 License

This project is open source and available for educational purposes.

---

## 🎓 Credits

- Designed for Spring Data JPA Interview Preparation
- Based on YouTube: "Spring Data JPA in ONE Project"
- Java 25 + Spring Boot 4.0.0

---

**Last Updated:** 2026-03-18  
**Version:** 1.0.0  
**Status:** ✅ Complete with All 25 Concepts

