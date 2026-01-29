package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.CartResponse;
import com.ecommerce.backend.service.CartService;
import jakarta.validation.constraints.Min;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@PreAuthorize("hasRole('USER')")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // ADD PRODUCT TO CART
    @PostMapping("/add")
    public String addToCart(
            @RequestParam Long productId,
            @RequestParam @Min(1) Integer quantity) {

        cartService.addToCart(productId, quantity);
        return "Product added to cart";
    }

    // VIEW CART
    @GetMapping
    public CartResponse viewCart() {
        return cartService.getMyCart();
    }

    // UPDATE ITEM QUANTITY
    @PutMapping("/item/{itemId}")
    public String updateItemQuantity(
            @PathVariable Long itemId,
            @RequestParam @Min(1) Integer quantity) {

        cartService.updateItemQuantity(itemId, quantity);
        return "Cart item updated";
    }

    // REMOVE ITEM
    @DeleteMapping("/item/{itemId}")
    public String removeItem(@PathVariable Long itemId) {
        cartService.removeItem(itemId);
        return "Cart item removed";
    }
}
