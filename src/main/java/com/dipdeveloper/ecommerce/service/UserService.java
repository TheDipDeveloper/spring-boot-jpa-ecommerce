package com.dipdeveloper.ecommerce.service;

import com.dipdeveloper.ecommerce.entity.User;
import com.dipdeveloper.ecommerce.dto.UserDTO;
import com.dipdeveloper.ecommerce.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * UserService demonstrating Spring Data JPA concepts:
 * Q12: Pagination using Pageable
 * Q19: save() vs saveAndFlush() - immediate database write
 * Q21: Using derived query methods
 * Q22: Update flow - fetch, modify, save
 * Q23: Using @Modifying queries
 * Q25: EntityManager for custom operations
 */
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // ============================
    // Q19: SAVE OPERATIONS
    // ============================

    /**
     * Q19: save() - Returns saved entity but doesn't guarantee DB flush
     * Safer option for most use cases
     */
    public User saveUser(User user) {
        return userRepository.save(user);
    }

    /**
     * Q19: saveAndFlush() - Immediately writes to database
     * Useful when you need the ID generated right away
     */
    public User saveUserAndFlush(User user) {
        return userRepository.saveAndFlush(user);
    }

    /**
     * Q19: saveAll() - Save multiple users
     */
    public List<User> saveAllUsers(List<User> users) {
        return userRepository.saveAll(users);
    }

    // ============================
    // Q12: PAGINATION
    // ============================

    /**
     * Q12: Get paginated users with sorting
     * Pageable handles pagination automatically
     * Returns Page object with metadata
     */
    @Transactional(readOnly = true)
    public Page<User> getUsersPaginated(int page, int size) {
        // PageRequest.of(pageNumber, pageSize, Sort.by("name"))
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return userRepository.findAll(pageable);
    }

    /**
     * Q12: Paginated search with sorting
     */
    @Transactional(readOnly = true)
    public Page<User> searchUsersByName(String name, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return userRepository.searchByName(name, pageable);
    }

    // ============================
    // Q22: UPDATE FLOW
    // ============================

    /**
     * Q22: Standard update flow:
     * 1. Fetch entity
     * 2. Modify properties
     * 3. Save (JPA auto-detects changes)
     */
    @Transactional
    public User updateUser(Long id, User updatedUser) {
        Optional<User> existingUser = userRepository.findById(id);

        if (existingUser.isPresent()) {
            User user = existingUser.get();
            user.setName(updatedUser.getName());
            user.setEmail(updatedUser.getEmail());

            return userRepository.save(user); // Updates due to dirty checking
        }

        return null;
    }

    /**
     * Q22: Partial update - only update email
     */
    @Transactional
    public void updateUserEmail(Long id, String newEmail) {
        userRepository.updateEmailById(newEmail, id);
    }

    // ============================
    // Q23: MODIFYING QUERIES
    // ============================

    /**
     * Q23: Bulk delete by email
     */
    @Transactional
    public int deleteUserByEmail(String email) {
        return userRepository.deleteByEmail(email);
    }

    /**
     * Q23: Bulk update multiple users
     */
    @Transactional
    public int updateMultipleUserEmails(String namePattern, String newEmail) {
        return userRepository.updateEmailByNamePattern(newEmail, namePattern);
    }

    // ============================
    // Q21: DERIVED QUERY METHODS
    // ============================

    /**
     * Q21: Uses derived query method from repository
     */
    @Transactional(readOnly = true)
    public List<User> getUsersByName(String name) {
        return userRepository.findByName(name);
    }

    /**
     * Q21: Derived query with Optional
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Q21: Derived query with containing (LIKE)
     */
    @Transactional(readOnly = true)
    public List<User> searchUsersByNameContaining(String nameFragment) {
        return userRepository.findByNameContaining(nameFragment);
    }

    // ============================
    // Q17: AVOID N+1 QUERIES
    // ============================

    /**
     * Q17: Fetch user with orders in single query (JOIN FETCH)
     * Prevents N+1 problem: 1 query for user + 1 per order
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserWithOrders(Long userId) {
        return userRepository.findByIdWithOrders(userId);
    }

    /**
     * Q17: Fetch all users with their orders
     */
    @Transactional(readOnly = true)
    public List<User> getAllUsersWithOrders() {
        return userRepository.findAllWithOrders();
    }

    // ============================
    // Q7 & Q8: QUERY METHODS
    // ============================

    /**
     * Q7: Using JPQL query
     */
    @Transactional(readOnly = true)
    public Optional<User> findByEmailJpql(String email) {
        return userRepository.findUserByEmailJpql(email);
    }

    /**
     * Q8: Using Native SQL query
     */
    @Transactional(readOnly = true)
    public Optional<User> findByEmailNative(String email) {
        return userRepository.findByEmailNative(email);
    }

    /**
     * Q8: Native query with LIKE
     */
    @Transactional(readOnly = true)
    public List<User> findByNameNativeLike(String namePattern) {
        return userRepository.findByNameLikeNative(namePattern);
    }

    // ============================
    // Q14: DTO CONVERSION
    // ============================

    /**
     * Q14: Convert Entity to DTO for API responses
     */
    public UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setOrderCount(user.getOrders() != null ? user.getOrders().size() : 0);
        return dto;
    }

    /**
     * Q14: Convert list of entities to DTOs
     */
    public List<UserDTO> convertToDTOList(List<User> users) {
        return users.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Q14: Return paginated DTOs
     */
    public Page<UserDTO> getUsersAsDTO(int page, int size) {
        Page<User> userPage = getUsersPaginated(page, size);
        return userPage.map(this::convertToDTO);
    }

    // ============================
    // CRUD OPERATIONS
    // ============================

    /**
     * Q19: Get user by ID
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Q5: Get all users
     */
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Delete user
     */
    @Transactional
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    /**
     * Check if user exists
     */
    @Transactional(readOnly = true)
    public boolean userExists(Long id) {
        return userRepository.existsById(id);
    }

    /**
     * Get total user count
     */
    @Transactional(readOnly = true)
    public long getTotalUsers() {
        return userRepository.count();
    }
}
