package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.WishlistResponse;
import com.ecommerce.backend.entity.User;

import java.util.List;

public interface WishlistService {

    // Add product to wishlist
    WishlistResponse addToWishlist(User user, Long productId);

    // Remove product from wishlist
    void removeFromWishlist(User user, Long productId);

    // View wishlist for user
    List<WishlistResponse> getWishlistByUser(User user);

    // Move wishlist item to cart
    void moveToCart(User user, Long productId);
}
