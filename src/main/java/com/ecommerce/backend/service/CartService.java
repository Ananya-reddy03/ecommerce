package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.CartItemResponse;
import com.ecommerce.backend.dto.CartResponse;
import com.ecommerce.backend.entity.Cart;
import com.ecommerce.backend.entity.CartItem;
import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.exception.BadRequestException;
import com.ecommerce.backend.exception.ResourceNotFoundException;
import com.ecommerce.backend.repository.CartItemRepository;
import com.ecommerce.backend.repository.CartRepository;
import com.ecommerce.backend.repository.ProductRepository;
import com.ecommerce.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;


    // ✅ REAL USER ID FROM JWT
    private Long getCurrentUserId() {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        String email = auth.getName(); // JWT subject

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"))
                .getId();
    }

    // =====================
    // ADD TO CART
    // =====================
    public void addToCart(Long productId, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new BadRequestException("Quantity must be greater than zero");
        }

        Long userId = getCurrentUserId();

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUserId(userId);
                    newCart.setItems(new ArrayList<>());
                    return cartRepository.save(newCart);
                });

        CartItem item = cartItemRepository
                .findByCartAndProduct(cart, product)
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setCart(cart);
                    newItem.setProduct(product);
                    newItem.setQuantity(0);
                    return newItem;
                });

        int availableStock = product.getQuantity();
        int existingQty = item.getQuantity();
        int requestedQty = quantity;

        if (existingQty + requestedQty > availableStock) {
            throw new BadRequestException(
                    "Only " + availableStock + " items available in stock"
            );
        }

        item.setQuantity(existingQty + requestedQty);
        cartItemRepository.save(item);
    }

    // =====================
    // VIEW CART (DTO)
    // =====================
    public CartResponse getMyCart() {

        Long userId = getCurrentUserId();

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        CartResponse response = new CartResponse();
        response.setCartId(cart.getId());
        response.setUserId(cart.getUserId());

        List<CartItemResponse> items =
                cart.getItems()
                        .stream()
                        .map(item -> {
                            CartItemResponse dto = new CartItemResponse();
                            dto.setItemId(item.getId());
                            dto.setProductId(item.getProduct().getId());
                            dto.setProductName(item.getProduct().getName());
                            dto.setPrice(item.getProduct().getPrice());
                            dto.setQuantity(item.getQuantity());
                            return dto;
                        })
                        .toList();

        response.setItems(items);
        return response;
    }

    // =====================
    // UPDATE ITEM
    // =====================
    public void updateItemQuantity(Long itemId, Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new BadRequestException("Quantity must be greater than zero");
        }

        Long userId = getCurrentUserId();

        CartItem item = cartItemRepository
                .findByIdAndCartUserId(itemId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Item not found"));

        Product product = item.getProduct();
        int availableStock = product.getQuantity();

        if (quantity > availableStock) {
            throw new BadRequestException(
                    "Only " + availableStock + " items available in stock"
            );
        }

        item.setQuantity(quantity);
        cartItemRepository.save(item);
    }

    // =====================
    // REMOVE ITEM
    // =====================
    public void removeItem(Long itemId) {

        Long userId = getCurrentUserId();

        CartItem item = cartItemRepository
                .findByIdAndCartUserId(itemId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Item not found"));

        cartItemRepository.delete(item);
    }
}
