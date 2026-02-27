package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.CategoryRequest;
import com.ecommerce.backend.dto.CategoryResponse;
import com.ecommerce.backend.entity.Category;
import com.ecommerce.backend.exception.BadRequestException;
import com.ecommerce.backend.exception.ResourceNotFoundException;
import com.ecommerce.backend.repository.CategoryRepository;
import com.ecommerce.backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    // ================= ADMIN — CREATE ROOT CATEGORY =================
    public void createRootCategory(CategoryRequest request) {

        if (categoryRepository.existsByName(request.getName())) {
            throw new BadRequestException("Category already exists");
        }

        Category category = new Category();
        category.setName(request.getName());
        category.setParent(null);

        categoryRepository.save(category);
    }

    // ================= ADMIN — UPDATE CATEGORY =================
    @Transactional
    public void updateCategory(Long categoryId, CategoryRequest request) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));

        // Optional: prevent duplicate names
        if (!category.getName().equalsIgnoreCase(request.getName())
                && categoryRepository.existsByName(request.getName())) {
            throw new BadRequestException("Category name already exists");
        }

        category.setName(request.getName());
        categoryRepository.save(category);
    }


    // ================= ADMIN — CREATE CHILD CATEGORY =================
    public void createChildCategory(Long parentId, CategoryRequest request) {

        Category parent = categoryRepository.findById(parentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Parent category not found"));

        if (categoryRepository.existsByName(request.getName())) {
            throw new BadRequestException("Category already exists");
        }

        Category child = new Category();
        child.setName(request.getName());
        child.setParent(parent);

        categoryRepository.save(child);
    }

    // ================= USER + ADMIN — ROOT CATEGORIES =================
    @Transactional(readOnly = true)
    public List<CategoryResponse> getRootCategories() {

        return categoryRepository.findByParentIsNull()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ================= USER + ADMIN — SUB CATEGORIES =================
    @Transactional(readOnly = true)
    public List<CategoryResponse> getSubCategories(Long parentId) {

        if (!categoryRepository.existsById(parentId)) {
            throw new ResourceNotFoundException("Category not found");
        }

        return categoryRepository.findByParentId(parentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ================= ADMIN — DELETE CATEGORY =================
    @Transactional
    public void deleteCategory(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));

        // ❌ has child categories
        if (categoryRepository.existsByParentId(categoryId)) {
            throw new BadRequestException(
                    "Cannot delete category with sub-categories");
        }

        // ❌ has products
        if (productRepository.existsByCategory(category)) {
            throw new BadRequestException(
                    "Cannot delete category with products");
        }

        categoryRepository.delete(category);
    }

    // ================= MAPPER =================
    private CategoryResponse mapToResponse(Category category) {

        CategoryResponse dto = new CategoryResponse();
        dto.setId(category.getId());
        dto.setName(category.getName());

        dto.setParentId(
                category.getParent() != null
                        ? category.getParent().getId()
                        : null
        );

        return dto;
    }

    // ================= INTERNAL — GET CATEGORY + ALL DESCENDANTS =================
    @Transactional(readOnly = true)
    public List<Category> getCategoryWithChildren(Category root) {

        List<Category> result = new ArrayList<>();
        Queue<Category> queue = new LinkedList<>();

        queue.add(root);

        while (!queue.isEmpty()) {
            Category current = queue.poll();
            result.add(current);

            // 🔥 using findByParentId (your method)
            List<Category> children =
                    categoryRepository.findByParentId(current.getId());

            queue.addAll(children);
        }

        return result;
    }


}
