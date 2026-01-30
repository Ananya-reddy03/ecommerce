package com.ecommerce.backend.controller;

import com.ecommerce.backend.dto.CategoryRequest;
import com.ecommerce.backend.dto.CategoryResponse;
import com.ecommerce.backend.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // ADMIN — CREATE ROOT CATEGORY
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public String createRootCategory(
            @Valid @RequestBody CategoryRequest request) {

        categoryService.createRootCategory(request);
        return "Root category created";
    }


    // ADMIN — CREATE CHILD CATEGORY
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{parentId}/children")
    public String createChildCategory(
            @PathVariable Long parentId,
            @Valid @RequestBody CategoryRequest request) {

        categoryService.createChildCategory(parentId, request);
        return "Sub-category created";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public String updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request
    ) {
        categoryService.updateCategory(id, request);
        return "Category updated successfully";
    }

    // USER + ADMIN — ROOT CATEGORIES
    @GetMapping
    public List<CategoryResponse> getRootCategories() {
        return categoryService.getRootCategories();
    }

    // USER + ADMIN — SUB CATEGORIES
    @GetMapping("/{id}/children")
    public List<CategoryResponse> getSubCategories(
            @PathVariable Long id) {

        return categoryService.getSubCategories(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public String deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return "Category deleted successfully";
    }

}
