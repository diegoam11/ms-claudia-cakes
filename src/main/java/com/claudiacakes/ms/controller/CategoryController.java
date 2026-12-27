package com.claudiacakes.ms.controller;

import com.claudiacakes.ms.api.CategoriesApi;
import com.claudiacakes.ms.api.dto.CategoryResponse;
import com.claudiacakes.ms.service.CategoryService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CategoryController implements CategoriesApi {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Override
    public ResponseEntity<List<CategoryResponse>> listCategories() {
        return ResponseEntity.ok(categoryService.listAll());
    }
}
