package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.OrderResponse;
import com.ecommerce.backend.dto.PlaceOrderRequest;
import com.ecommerce.backend.entity.OrderStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

    public interface OrderService {

        // ================= USER =================

        OrderResponse placeOrder(PlaceOrderRequest request);

        Page<OrderResponse> getMyOrders(Pageable pageable);

        void cancelOrder(Long orderId);

        // ================= ADMIN =================

        Page<OrderResponse> getAllOrders(Pageable pageable);

        Page<OrderResponse> getOrdersByStatus(
                OrderStatus status,
                Pageable pageable
        );

        OrderResponse getOrderById(Long orderId);

        void updateOrderStatus(Long orderId, OrderStatus status);
    }
