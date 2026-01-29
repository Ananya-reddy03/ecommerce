package com.ecommerce.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryRequest {

    @NotBlank
    private String name;

    // null for MEN / WOMEN / KIDS
    private Long parentId;
}

