package com.ecommerce.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Product name (e.g. Nike Air Max)
    @Column(nullable = false)
    private String name;

    // Detailed description
    @Column(nullable = false, length = 1000)
    private String description;

    // Price (use BigDecimal always for money)
    @Column(nullable = false)
    private BigDecimal price;

    // Available stock quantity
    @Column(nullable = false)
    private Integer quantity;

    // Category mapping (MEN / WOMEN / KIDS, Shirts, Pants etc.)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    //for product images
    @Column(nullable = false)
    private String imageUrl;

    @Version
    private Long version;

    // Product creation timestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}