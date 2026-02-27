package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.ProductRequest;
import com.ecommerce.backend.dto.ProductResponse;
import com.ecommerce.backend.entity.Category;
import com.ecommerce.backend.entity.Product;
import com.ecommerce.backend.exception.BadRequestException;
import com.ecommerce.backend.exception.ResourceNotFoundException;
import com.ecommerce.backend.repository.CategoryRepository;
import com.ecommerce.backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.*;
import org.springframework.web.multipart.MultipartFile;

@RequiredArgsConstructor
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    // ======================================================
    // ADMIN — ADD PRODUCT
    // ======================================================
    public void addProduct(ProductRequest dto, MultipartFile image) throws IOException {

        if (image == null || image.isEmpty()) {
            throw new BadRequestException("Product image is required");
        }

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));

        // Ensure directory exists
        File productDir = new File(uploadDir, "products");
        if (!productDir.exists()) {
            productDir.mkdirs();
        }

        // Save image
        String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
        File destination = new File(productDir, fileName);
        image.transferTo(destination);

        Product product = new Product();
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setQuantity(dto.getQuantity());
        product.setCategory(category);
        product.setImageUrl("/uploads/products/" + fileName);

        productRepository.save(product);
    }

    // ======================================================
    // USER + ADMIN — GET PRODUCTS (PARENT + CHILD LOGIC)
    // ======================================================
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

        // 🔹 CASE 1: No category → ALL products
        if (categoryId == null) {
            productPage = productRepository.findAll(pageable);
        }
        else {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Category not found"));

            // 🔹 CASE 2: Parent category → include all subcategories
            if (category.getParent() == null) {

                List<Category> categories = new ArrayList<>();
                categories.add(category);

                // Fetch direct children (MEN → PANTS, SHIRTS)
                List<Category> subCategories =
                        categoryRepository.findByParentId(category.getId());

                categories.addAll(subCategories);

                productPage =
                        productRepository.findByCategoryIn(categories, pageable);
            }
            // 🔹 CASE 3: Leaf category (subcategory)
            else {
                productPage =
                        productRepository.findByCategory(category, pageable);
            }
        }

        return productPage.map(this::mapToDTO);
    }

    // ======================================================
    // ADMIN — UPDATE PRODUCT
    // ======================================================
    public void updateProduct(Long id, ProductRequest dto, MultipartFile image)
            throws IOException {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setQuantity(dto.getQuantity());
        product.setCategory(category);

        if (image != null && !image.isEmpty()) {

            // Delete old image
            if (product.getImageUrl() != null) {
                File oldFile = new File(
                        uploadDir + product.getImageUrl().replace("/uploads", "")
                );
                if (oldFile.exists()) {
                    oldFile.delete();
                }
            }

            File productDir = new File(uploadDir, "products");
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

    // ======================================================
    // ADMIN — DELETE PRODUCT
    // ======================================================
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        if (product.getImageUrl() != null) {
            File imageFile = new File(
                    uploadDir + product.getImageUrl().replace("/uploads", "")
            );
            if (imageFile.exists()) {
                imageFile.delete();
            }
        }

        productRepository.delete(product);
    }

    // ======================================================
    // MAPPER
    // ======================================================
    private ProductResponse mapToDTO(Product product) {

        ProductResponse dto = new ProductResponse();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setQuantity(product.getQuantity());

        dto.setCategoryId(product.getCategory().getId());
        dto.setCategoryName(product.getCategory().getName());

        // OPTIONAL: helpful for frontend breadcrumb
        if (product.getCategory().getParent() != null) {
            dto.setParentCategoryName(
                    product.getCategory().getParent().getName()
            );
        }

        dto.setImageUrl(product.getImageUrl());
        return dto;
    }
}
