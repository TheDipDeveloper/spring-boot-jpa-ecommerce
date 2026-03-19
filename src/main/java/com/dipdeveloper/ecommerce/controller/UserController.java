package com.dipdeveloper.ecommerce.controller;

import com.dipdeveloper.ecommerce.entity.User;
import com.dipdeveloper.ecommerce.dto.UserDTO;
import com.dipdeveloper.ecommerce.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * UserController demonstrating Spring Data JPA REST APIs
 * Q24: Spring Boot simplifies REST endpoint creation
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    // ============================
    // CREATE - POST
    // ============================

    /**
     * Create a new user
     * Q19: Uses saveUser() method
     */
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        User savedUser = userService.saveUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
    }

    /**
     * Create user and flush immediately to DB
     * Q19: saveAndFlush() for immediate DB write
     */
    @PostMapping("/flush")
    public ResponseEntity<User> createUserWithFlush(@RequestBody User user) {
        User savedUser = userService.saveUserAndFlush(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
    }

    /**
     * Create multiple users at once
     * Q19: saveAll() for batch operations
     */
    @PostMapping("/batch")
    public ResponseEntity<List<User>> createMultipleUsers(@RequestBody List<User> users) {
        List<User> savedUsers = userService.saveAllUsers(users);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedUsers);
    }

    // ============================
    // READ - GET
    // ============================

    /**
     * Get all users (pagination optional)
     * Q12: Paginated response
     */
    @GetMapping
    public ResponseEntity<Page<User>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Page<User> users = userService.getUsersPaginated(page, size);
        return ResponseEntity.ok(users);
    }

    /**
     * Get users as DTOs
     * Q14: Convert entities to DTOs for API response
     */
    @GetMapping("/dto")
    public ResponseEntity<Page<UserDTO>> getAllUsersAsDTO(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Page<UserDTO> userDTOs = userService.getUsersAsDTO(page, size);
        return ResponseEntity.ok(userDTOs);
    }

    /**
     * Get user by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        Optional<User> user = userService.getUserById(id);
        return user.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Get user with all orders in single query
     * Q17: Avoid N+1 queries using JOIN FETCH
     */
    @GetMapping("/{id}/with-orders")
    public ResponseEntity<User> getUserWithOrders(@PathVariable Long id) {
        Optional<User> user = userService.getUserWithOrders(id);
        return user.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Get all users with their orders
     * Q17: JOIN FETCH to prevent N+1 problem
     */
    @GetMapping("/with-orders/all")
    public ResponseEntity<List<User>> getAllUsersWithOrders() {
        List<User> users = userService.getAllUsersWithOrders();
        return ResponseEntity.ok(users);
    }

    // ============================
    // Q21: DERIVED QUERY METHODS
    // ============================

    /**
     * Search by name
     * Q21: Uses findByName() derived query
     */
    @GetMapping("/search/name")
    public ResponseEntity<List<User>> searchByName(@RequestParam String name) {
        List<User> users = userService.getUsersByName(name);
        return ResponseEntity.ok(users);
    }

    /**
     * Search by name containing (LIKE)
     * Q21: Derived query with containing
     */
    @GetMapping("/search/name-contains")
    public ResponseEntity<List<User>> searchByNameContaining(@RequestParam String nameFragment) {
        List<User> users = userService.searchUsersByNameContaining(nameFragment);
        return ResponseEntity.ok(users);
    }

    /**
     * Find by email
     * Q21: findByEmail() derived query
     */
    @GetMapping("/search/email")
    public ResponseEntity<User> findByEmail(@RequestParam String email) {
        Optional<User> user = userService.getUserByEmail(email);
        return user.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ============================
    // Q7 & Q8: QUERY METHODS
    // ============================

    /**
     * Q7: JPQL query to find by email
     */
    @GetMapping("/search/email-jpql")
    public ResponseEntity<User> findByEmailJpql(@RequestParam String email) {
        Optional<User> user = userService.findByEmailJpql(email);
        return user.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Q8: Native SQL query to find by email
     */
    @GetMapping("/search/email-native")
    public ResponseEntity<User> findByEmailNative(@RequestParam String email) {
        Optional<User> user = userService.findByEmailNative(email);
        return user.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Q8: Native query with LIKE
     */
    @GetMapping("/search/name-native")
    public ResponseEntity<List<User>> findByNameNativeLike(@RequestParam String namePattern) {
        List<User> users = userService.findByNameNativeLike(namePattern);
        return ResponseEntity.ok(users);
    }

    /**
     * Q12: Paginated search by name
     */
    @GetMapping("/search/paginated")
    public ResponseEntity<Page<User>> searchByNamePaginated(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Page<User> users = userService.searchUsersByName(name, page, size);
        return ResponseEntity.ok(users);
    }

    // ============================
    // UPDATE - PUT/PATCH
    // ============================

    /**
     * Update entire user
     * Q22: Standard update flow - fetch, modify, save
     */
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User updatedUser) {
        User user = userService.updateUser(id, updatedUser);
        if (user != null) {
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Partial update - update only email
     * Q23: Using @Modifying query for direct update
     */
    @PatchMapping("/{id}/email")
    public ResponseEntity<Void> updateUserEmail(
            @PathVariable Long id,
            @RequestParam String newEmail) {
        userService.updateUserEmail(id, newEmail);
        return ResponseEntity.ok().build();
    }

    /**
     * Bulk update emails by name pattern
     * Q23: Bulk @Modifying query
     */
    @PatchMapping("/bulk/email")
    public ResponseEntity<Integer> bulkUpdateEmails(
            @RequestParam String namePattern,
            @RequestParam String newEmail) {
        int updatedCount = userService.updateMultipleUserEmails(namePattern, newEmail);
        return ResponseEntity.ok(updatedCount);
    }

    // ============================
    // DELETE
    // ============================

    /**
     * Delete user by ID
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        if (userService.userExists(id)) {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Delete by email
     * Q23: Using @Modifying query for delete
     */
    @DeleteMapping("/by-email")
    public ResponseEntity<Integer> deleteByEmail(@RequestParam String email) {
        int deletedCount = userService.deleteUserByEmail(email);
        return ResponseEntity.ok(deletedCount);
    }

    // ============================
    // UTILITY ENDPOINTS
    // ============================

    /**
     * Get total user count
     */
    @GetMapping("/count")
    public ResponseEntity<Long> getTotalUsers() {
        long count = userService.getTotalUsers();
        return ResponseEntity.ok(count);
    }

    /**
     * Check if user exists
     */
    @GetMapping("/{id}/exists")
    public ResponseEntity<Boolean> userExists(@PathVariable Long id) {
        boolean exists = userService.userExists(id);
        return ResponseEntity.ok(exists);
    }
}
