package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.ProductRequest;
import com.ecommerce.backend.dto.ProductResponse;
import com.ecommerce.backend.entity.Category;
import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.exception.BadRequestException;
import com.ecommerce.backend.exception.ResourceNotFoundException;
import com.ecommerce.backend.repository.CategoryRepository;
import com.ecommerce.backend.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.UUID;
import org.springframework.data.domain.*;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Value("${file.upload-dir}")
    private String uploadDir; // e.g. C:/Users/ananya/ecommerce-images/uploads

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // =========================
    // ADMIN — ADD PRODUCT
    // =========================
    public void addProduct(ProductRequest dto, MultipartFile image) throws IOException {

        if (image == null || image.isEmpty()) {
            throw new BadRequestException("Product image is required");
        }

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        // 📁 Ensure directory exists
        File productDir = new File(uploadDir + File.separator + "products");
        if (!productDir.exists()) {
            productDir.mkdirs();
        }

        // 🖼 Save image
        String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
        File destination = new File(productDir, fileName);
        image.transferTo(destination);

        String imageUrl = "/uploads/products/" + fileName;

        Product product = new Product();
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setQuantity(dto.getQuantity());
        product.setCategory(category);
        product.setImageUrl(imageUrl);

        productRepository.save(product);
    }

    // =========================
    // USER + ADMIN — GET PRODUCTS
    // =========================
    public Page<ProductResponse> getProducts(
            Long categoryId,
            int page,
            int size,
            String sortBy,
            String direction
    ) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> productPage;

        if (categoryId != null) {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            productPage = productRepository.findByCategory(category, pageable);
        } else {
            productPage = productRepository.findAll(pageable);
        }

        return productPage.map(this::mapToDTO);
    }

    // =========================
    // ADMIN — UPDATE PRODUCT
    // =========================
    public void updateProduct(Long id, ProductRequest dto, MultipartFile image) throws IOException {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setQuantity(dto.getQuantity());
        product.setCategory(category);

        // 🖼 Update image if provided
        if (image != null && !image.isEmpty()) {

            // delete old image
            if (product.getImageUrl() != null) {
                File oldFile = new File(uploadDir + product.getImageUrl());
                if (oldFile.exists()) {
                    oldFile.delete();
                }
            }

            File productDir = new File(uploadDir + File.separator + "products");
            if (!productDir.exists()) {
                productDir.mkdirs();
            }

            String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
            File destination = new File(productDir, fileName);
            image.transferTo(destination);

            product.setImageUrl("/uploads/products/" + fileName);
        }

        productRepository.save(product);
    }

    // =========================
    // ADMIN — DELETE PRODUCT
    // =========================
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        // delete image
        if (product.getImageUrl() != null) {
            File imageFile = new File(uploadDir + product.getImageUrl());
            if (imageFile.exists()) {
                imageFile.delete();
            }
        }

        productRepository.delete(product);
    }

    // =========================
    // MAPPER
    // =========================
    private ProductResponse mapToDTO(Product product) {

        ProductResponse dto = new ProductResponse();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setQuantity(product.getQuantity());

        dto.setCategoryId(product.getCategory().getId());
        dto.setCategoryName(product.getCategory().getName());
        dto.setImageUrl(product.getImageUrl());

        return dto;
    }
}
