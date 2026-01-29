package com.ecommerce.backend.repository;

import com.ecommerce.backend.entity.Order;
import com.ecommerce.backend.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // USER (PAGINATED)
    Page<Order> findByUserId(Long userId, Pageable pageable);

    // ADMIN (PAGINATED)
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
}


