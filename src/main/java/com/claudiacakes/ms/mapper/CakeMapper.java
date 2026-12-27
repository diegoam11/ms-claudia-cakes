package com.claudiacakes.ms.mapper;

import com.claudiacakes.ms.api.dto.CakeResponse;
import com.claudiacakes.ms.api.dto.CategoryResponse;
import com.claudiacakes.ms.config.AppProperties;
import com.claudiacakes.ms.entity.CakeEntity;
import com.claudiacakes.ms.entity.CategoryEntity;
import java.net.URI;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CakeMapper {

    private final CategoryMapper categoryMapper;
    private final AppProperties appProperties;

    public CakeMapper(CategoryMapper categoryMapper, AppProperties appProperties) {
        this.categoryMapper = categoryMapper;
        this.appProperties = appProperties;
    }

    public CakeResponse toResponse(CakeEntity entity) {
        List<CategoryResponse> categories = entity.getCategories().stream()
                .sorted(Comparator.comparing(CategoryEntity::getName, String.CASE_INSENSITIVE_ORDER))
                .map(categoryMapper::toResponse)
                .toList();

        URI imageUrl = URI.create(appProperties.media().buildPublicUrl(entity.getImageKey()));

        return new CakeResponse(entity.getId(), entity.getName(), imageUrl, categories)
                .publishedAt(entity.getPublishedAt())
                .displayOrder(entity.getDisplayOrder());
    }
}
