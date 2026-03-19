package com.dipdeveloper.ecommerce.repository;

import com.dipdeveloper.ecommerce.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * UserRepository demonstrating Spring Data JPA concepts:
 * Q5: JpaRepository provides CRUD + pagination
 * Q6: JpaRepository extends CrudRepository
 * Q7: JPQL Query with @Query
 * Q8: Native Query with nativeQuery=true
 * Q21: Derived Query Methods
 * Q23: Modifying Query with @Modifying
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // ============================
    // Q21: DERIVED QUERY METHODS
    // ============================
    // Spring generates SQL automatically from method names

    /**
     * Find users by name
     * Q21: Derived query - Spring generates JPQL automatically
     */
    List<User> findByName(String name);

    /**
     * Find users by email
     */
    Optional<User> findByEmail(String email);

    /**
     * Find users by name containing (LIKE query)
     */
    List<User> findByNameContaining(String name);

    /**
     * Find users by email and name
     */
    Optional<User> findByEmailAndName(String email, String name);

    // ============================
    // Q7: JPQL QUERIES
    // ============================
    // Java Persistence Query Language - database agnostic

    /**
     * Q7: JPQL query to find user by email
     * SELECT u FROM User u WHERE u.email = :email
     */
    @Query("SELECT u FROM User u WHERE u.email = :email")
    Optional<User> findUserByEmailJpql(@Param("email") String email);

    /**
     * Q7: JPQL query with positional parameter
     */
    @Query("SELECT u FROM User u WHERE u.name = ?1")
    List<User> findUsersByNameJpql(String name);

    /**
     * Q17: Using JOIN FETCH to avoid N+1 queries
     * Eagerly loads orders to prevent lazy loading issues
     */
    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.orders WHERE u.id = :id")
    Optional<User> findByIdWithOrders(@Param("id") Long id);

    /**
     * Q17: Fetch all users with their orders
     */
    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.orders")
    List<User> findAllWithOrders();

    // ============================
    // Q8: NATIVE QUERIES
    // ============================
    // Raw SQL queries - database specific

    /**
     * Q8: Native SQL query to find user by name
     * nativeQuery=true enables raw SQL
     */
    @Query(value = "SELECT * FROM users WHERE name = ?1", nativeQuery = true)
    List<User> findByNameNative(String name);

    /**
     * Q8: Native query with named parameter
     */
    @Query(value = "SELECT * FROM users WHERE email = :email", nativeQuery = true)
    Optional<User> findByEmailNative(@Param("email") String email);

    /**
     * Q8: Native query with LIKE
     */
    @Query(value = "SELECT * FROM users WHERE name LIKE %?1%", nativeQuery = true)
    List<User> findByNameLikeNative(String name);

    // ============================
    // Q23: MODIFYING QUERIES
    // ============================
    // For UPDATE and DELETE operations

    /**
     * Q23: Modifying query to update email
     * @Modifying required for INSERT, UPDATE, DELETE
     */
    @Modifying
    @Query("UPDATE User u SET u.email = :email WHERE u.id = :id")
    void updateEmailById(@Param("email") String email, @Param("id") Long id);

    /**
     * Q23: Delete user by email
     */
    @Modifying
    @Query("DELETE FROM User u WHERE u.email = :email")
    int deleteByEmail(@Param("email") String email);

    /**
     * Q23: Bulk update email for multiple users
     */
    @Modifying
    @Query("UPDATE User u SET u.email = :newEmail WHERE u.name LIKE %:namePattern%")
    int updateEmailByNamePattern(@Param("newEmail") String newEmail, @Param("namePattern") String namePattern);

    // ============================
    // Q12: PAGINATION & SORTING
    // ============================

    /**
     * Q12: Pagination using Pageable
     * Page<T> returns paginated results with metadata
     */
    Page<User> findAll(Pageable pageable);

    /**
     * Q12: Find with pagination and sorting
     */
    @Query("SELECT u FROM User u WHERE u.name LIKE %:name%")
    Page<User> searchByName(@Param("name") String name, Pageable pageable);

    // ============================
    // Q13: PROJECTIONS
    // ============================

    /**
     * Q13: Return only specific columns using projection
     */
    @Query("SELECT u.id, u.name, u.email FROM User u WHERE u.id = :id")
    Object[] findUserProjection(@Param("id") Long id);
}
