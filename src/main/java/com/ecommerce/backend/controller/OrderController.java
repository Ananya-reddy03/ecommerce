package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.OrderResponse;
import com.ecommerce.backend.dto.PlaceOrderRequest;
import com.ecommerce.backend.entity.OrderStatus;
import com.ecommerce.backend.service.OrderService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // USER → PLACE ORDER
    @PostMapping("/checkout")
    @PreAuthorize("hasRole('USER')")
    public OrderResponse checkout(
            @RequestBody PlaceOrderRequest request) {

        return orderService.placeOrder(request);
    }

    // 2️⃣ USER → CANCEL ORDER
    @PutMapping("/{orderId}/cancel")
    @PreAuthorize("hasRole('USER')")
    public String cancelOrder(@PathVariable Long orderId) {

        orderService.cancelOrder(orderId);
        return "Order cancelled successfully";
    }


    // USER → VIEW OWN ORDERS
    @GetMapping("/my")
    @PreAuthorize("hasRole('USER')")
    public Page<OrderResponse> myOrders(Pageable pageable) {

        return orderService.getMyOrders(pageable);
    }
}
