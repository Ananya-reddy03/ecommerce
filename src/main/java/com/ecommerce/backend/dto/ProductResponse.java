package com.ecommerce.backend.dto;
import lombok.*;
import java.math.BigDecimal;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer quantity;
    private Long categoryId;
    private String categoryName;

    // ✅(for MEN / WOMEN / KIDS)
    private String parentCategoryName;
    private String imageUrl;

}