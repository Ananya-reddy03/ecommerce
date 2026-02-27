package com.ecommerce.backend.repository;

import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Existing (for leaf category)
    Page<Product> findByCategory(Category category, Pageable pageable);

    // ✅ NEW — for parent category (fetch via subcategories)
    Page<Product> findByCategoryIn(List<Category> categories, Pageable pageable);

    boolean existsByCategory(Category category);

    Page<Product> findAll(Pageable pageable);
}

