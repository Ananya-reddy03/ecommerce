package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.OrderItemResponse;
import com.ecommerce.backend.dto.OrderResponse;
import com.ecommerce.backend.dto.PlaceOrderRequest;
import com.ecommerce.backend.entity.*;
import com.ecommerce.backend.exception.BadRequestException;
import com.ecommerce.backend.exception.ResourceNotFoundException;
import com.ecommerce.backend.repository.AddressRepository;
import com.ecommerce.backend.repository.CartRepository;
import com.ecommerce.backend.repository.OrderRepository;
import com.ecommerce.backend.repository.UserRepository;
import com.ecommerce.backend.security.SecurityUtil;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public OrderServiceImpl(
            OrderRepository orderRepository,
            CartRepository cartRepository,
            AddressRepository addressRepository,
            UserRepository userRepository
    ) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    // ================= USER → PLACE ORDER =================
    @Override
    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest request) {

        // 1️⃣ Get logged-in user
        String email = SecurityUtil.getCurrentUserEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        // 2️⃣ Validate address ownership
        Address address = addressRepository
                .findByIdAndUserId(request.getAddressId(), user.getId())
                .orElseThrow(() ->
                        new BadRequestException("Invalid address"));

        // 3️⃣ Fetch cart
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        // 4️⃣ Create Order
        Order order = new Order();
        order.setUser(user);

        // Address snapshot
        order.setFullName(address.getFullName());
        order.setPhone(address.getPhone());
        order.setStreet(address.getStreet());
        order.setLandmark(address.getLandmark());
        order.setCity(address.getCity());
        order.setState(address.getState());
        order.setPostalCode(address.getPostalCode());
        order.setCountry(address.getCountry());

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        // 5️⃣ Convert CartItem → OrderItem
        for (CartItem cartItem : cart.getItems()) {

            Product product = cartItem.getProduct();

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setPrice(product.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());

            orderItems.add(orderItem);

            BigDecimal itemTotal =
                    product.getPrice()
                            .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            totalAmount = totalAmount.add(itemTotal);
        }

        order.setItems(orderItems);
        order.setTotalAmount(totalAmount);

        // 6️⃣ Save order
        Order savedOrder = orderRepository.save(order);

        // 7️⃣ Clear cart
        cart.getItems().clear();
        cartRepository.save(cart);

        return mapToResponse(savedOrder);
    }

    // ================= USER → VIEW OWN ORDERS =================
    @Override
    public Page<OrderResponse> getMyOrders(Pageable pageable) {

        String email = SecurityUtil.getCurrentUserEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return orderRepository
                .findByUserId(user.getId(), pageable)
                .map(this::mapToResponse);
    }

    // ================= ADMIN → VIEW ALL ORDERS =================
    @Override
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        return orderRepository
                .findAll(pageable)
                .map(this::mapToResponse);
    }

    // ================= ADMIN → UPDATE ORDER STATUS =================
    @Override
    public void updateOrderStatus(Long orderId, OrderStatus status) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new BadRequestException(
                    "Delivered orders cannot be modified");
        }

        order.setStatus(status);
        orderRepository.save(order);
    }

    // ================= ADMIN → FILTER BY STATUS =================
    @Override
    public Page<OrderResponse> getOrdersByStatus(
            OrderStatus status,
            Pageable pageable
    ) {
        return orderRepository
                .findByStatus(status, pageable)
                .map(this::mapToResponse);
    }

    // ================= ADMIN → VIEW SINGLE ORDER =================
    @Override
    public OrderResponse getOrderById(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        return mapToResponse(order);
    }

    // ================= ENTITY → DTO MAPPER =================
    private OrderResponse mapToResponse(Order order) {

        List<OrderItemResponse> items =
                order.getItems().stream()
                        .map(i -> new OrderItemResponse(
                                i.getProductId(),
                                i.getProductName(),
                                i.getPrice(),
                                i.getQuantity()
                        ))
                        .toList();

        return new OrderResponse(
                order.getId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                items
        );
    }
}
