package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.OrderResponse;
import com.ecommerce.backend.entity.OrderStatus;
import com.ecommerce.backend.service.OrderService;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/orders")
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // ADMIN → VIEW ALL ORDERS
    @GetMapping
    public Page<OrderResponse> allOrders(Pageable pageable) {
        return orderService.getAllOrders(pageable);
    }

    // ADMIN → FILTER BY STATUS
    @GetMapping("/status/{status}")
    public Page<OrderResponse> getOrdersByStatus(
            @PathVariable OrderStatus status,
            Pageable pageable) {

        return orderService.getOrdersByStatus(status, pageable);
    }

    // ADMIN → VIEW SINGLE ORDER
    @GetMapping("/{orderId}")
    public OrderResponse getOrderById(
            @PathVariable Long orderId) {

        return orderService.getOrderById(orderId);
    }

    // ADMIN → UPDATE ORDER STATUS
    @PutMapping("/{orderId}/status")
    public String updateStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status) {

        orderService.updateOrderStatus(orderId, status);
        return "Order status updated";
    }
}
