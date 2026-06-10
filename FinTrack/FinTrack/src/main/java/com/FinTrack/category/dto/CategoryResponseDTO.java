package com.FinTrack.category.dto;

import com.FinTrack.category.CategoryType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CategoryResponseDTO {

    private Long id;
    private String name;
    private CategoryType type;
    private String icon;
    private String description;
}