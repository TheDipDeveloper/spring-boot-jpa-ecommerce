package com.dipdeveloper.ecommerce.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Order Entity demonstrating Spring Data JPA concepts:
 * Q9: JPQL vs SQL difference
 * Q11: Many-to-One relationship (inverse of User.orders)
 * Q16: Bidirectional mapping using @JoinColumn
 * Q17: Avoid N+1 using JOIN FETCH
 */
@Entity
@Table(name = "orders")
public class Order {

    @Id // Q4: Primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Q16: Bidirectional mapping - Many orders belong to one user
    // Q17: Use JOIN FETCH to avoid N+1 queries
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Double totalAmount;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    // Constructors
    public Order() {}

    public Order(User user, Double totalAmount) {
        this.user = user;
        this.totalAmount = totalAmount;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", totalAmount=" + totalAmount +
                ", createdAt=" + createdAt +
                '}';
    }
}
