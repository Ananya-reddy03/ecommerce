package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.WishlistResponse;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.repository.UserRepository;
import com.ecommerce.backend.security.SecurityUtil;
import com.ecommerce.backend.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class WishlistController {

    private final WishlistService wishlistService;
    private final UserRepository userRepository;

    // =========================
    // GET CURRENT USER
    // =========================
    private User getCurrentUser() {
        String email = SecurityUtil.getCurrentUserEmail();
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // =========================
    // ADD TO WISHLIST
    // =========================
    @PostMapping("/add/{productId}")
    public ResponseEntity<WishlistResponse> addToWishlist(
            @PathVariable Long productId
    ) {
        User user = getCurrentUser();
        WishlistResponse response =
                wishlistService.addToWishlist(user, productId);
        return ResponseEntity.ok(response);
    }

    // =========================
    // REMOVE FROM WISHLIST
    // =========================
    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<Void> removeFromWishlist(
            @PathVariable Long productId
    ) {
        User user = getCurrentUser();
        wishlistService.removeFromWishlist(user, productId);
        return ResponseEntity.noContent().build();
    }

    // =========================
    // VIEW WISHLIST
    // =========================
    @GetMapping
    public ResponseEntity<List<WishlistResponse>> getWishlist() {
        User user = getCurrentUser();
        List<WishlistResponse> wishlist =
                wishlistService.getWishlistByUser(user);
        return ResponseEntity.ok(wishlist);
    }

    // =========================
    // MOVE WISHLIST ITEM → CART
    // =========================
    @PostMapping("/move-to-cart/{productId}")
    public ResponseEntity<String> moveToCart(
            @PathVariable Long productId
    ) {
        User user = getCurrentUser();
        wishlistService.moveToCart(user, productId);
        return ResponseEntity.ok("Product moved to cart successfully");
    }
}
