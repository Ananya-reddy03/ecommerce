package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.WishlistResponse;
import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.entity.User;
import com.ecommerce.backend.entity.Wishlist;
import com.ecommerce.backend.exception.BadRequestException;
import com.ecommerce.backend.exception.ResourceNotFoundException;
import com.ecommerce.backend.repository.ProductRepository;
import com.ecommerce.backend.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;

    // =========================
    // ADD TO WISHLIST
    // =========================
    @Override
    public WishlistResponse addToWishlist(User user, Long productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        // Prevent duplicates
        if (wishlistRepository.findByUserAndProductId(user, productId).isPresent()) {
            throw new BadRequestException("Product already in wishlist");
        }

        Wishlist wishlist = Wishlist.builder()
                .user(user)
                .product(product)
                .build();

        Wishlist saved = wishlistRepository.save(wishlist);
        return mapToResponse(saved);
    }

    // =========================
    // REMOVE FROM WISHLIST
    // =========================
    @Override
    public void removeFromWishlist(User user, Long productId) {

        Wishlist wishlist = wishlistRepository
                .findByUserAndProductId(user, productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found in wishlist"));

        wishlistRepository.delete(wishlist);
    }

    // =========================
    // VIEW WISHLIST
    // =========================
    @Override
    public List<WishlistResponse> getWishlistByUser(User user) {

        return wishlistRepository.findByUser(user)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // =========================
    // MOVE WISHLIST ITEM → CART
    // =========================
    @Override
    public void moveToCart(User user, Long productId) {

        Wishlist wishlist = wishlistRepository
                .findByUserAndProductId(user, productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found in wishlist"));

        Product product = wishlist.getProduct();

        // Stock check
        if (product.getQuantity() <= 0) {
            throw new BadRequestException("Product is out of stock");
        }

        // Add exactly 1 quantity to cart
        cartService.addToCart(product.getId(), 1);

        // Remove from wishlist after successful cart add
        wishlistRepository.delete(wishlist);
    }

    // =========================
    // ENTITY → RESPONSE MAPPER
    // =========================
    private WishlistResponse mapToResponse(Wishlist wishlist) {

        return new WishlistResponse(
                wishlist.getId(),
                wishlist.getProduct().getId(),
                wishlist.getProduct().getName(),
                wishlist.getProduct().getPrice(),
                wishlist.getProduct().getImageUrl()
        );
    }
}
