package com.dipdeveloper.ecommerce.projection;

import java.time.LocalDateTime;

/**
 * User Projection demonstrating Spring Data JPA concepts:
 * Q13: Projection - Fetch only specific columns from database
 * Improves performance by reducing data transfer
 * Can be interface or class-based
 */
public interface UserProjection {
    Long getId();
    String getName();
    String getEmail();
    LocalDateTime getCreatedAt();
}

