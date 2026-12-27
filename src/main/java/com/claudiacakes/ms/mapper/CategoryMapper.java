package com.claudiacakes.ms.mapper;

import com.claudiacakes.ms.api.dto.CategoryResponse;
import com.claudiacakes.ms.entity.CategoryEntity;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public CategoryResponse toResponse(CategoryEntity entity) {
        return new CategoryResponse(entity.getId(), entity.getName(), entity.resolveDisplayName());
    }
}
