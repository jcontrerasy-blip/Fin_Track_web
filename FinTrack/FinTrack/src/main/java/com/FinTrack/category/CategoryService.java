package com.FinTrack.category;

import com.FinTrack.category.dto.CategoryResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<CategoryResponseDTO> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    public List<CategoryResponseDTO> getCategoriesByType(CategoryType type) {
        return categoryRepository.findByType(type)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    private CategoryResponseDTO mapToDTO(Category c) {
        return CategoryResponseDTO.builder()
                .id(c.getId())
                .name(c.getName())
                .type(c.getType())
                .icon(c.getIcon())
                .description(c.getDescription())
                .build();
    }
}