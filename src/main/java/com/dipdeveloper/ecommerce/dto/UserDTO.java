package com.dipdeveloper.ecommerce.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * User DTO (Data Transfer Object) demonstrating Spring Data JPA concepts:
 * Q14: DTO for data transfer between layers
 * DTOs separate API responses from internal entity models
 * Allows selective field exposure and transformation
 */
public class UserDTO {
    private Long id;
    private String name;
    private String email;
    private LocalDateTime createdAt;
    private int orderCount;

    // Constructors
    public UserDTO() {}

    public UserDTO(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public UserDTO(Long id, String name, String email, LocalDateTime createdAt, int orderCount) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.createdAt = createdAt;
        this.orderCount = orderCount;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public int getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(int orderCount) {
        this.orderCount = orderCount;
    }

    @Override
    public String toString() {
        return "UserDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", createdAt=" + createdAt +
                ", orderCount=" + orderCount +
                '}';
    }
}

