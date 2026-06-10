package com.FinTrack.category;

import com.FinTrack.category.dto.CategoryResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<List<CategoryResponseDTO>> getCategories(
            @RequestParam(required = false) CategoryType type) {

        List<CategoryResponseDTO> result = (type != null)
                ? categoryService.getCategoriesByType(type)
                : categoryService.getAllCategories();

        return ResponseEntity.ok(result);
    }
}