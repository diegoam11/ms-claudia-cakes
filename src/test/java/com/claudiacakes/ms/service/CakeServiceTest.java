package com.claudiacakes.ms.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.claudiacakes.ms.api.dto.CakePageResponse;
import com.claudiacakes.ms.config.AppProperties;
import com.claudiacakes.ms.entity.CakeEntity;
import com.claudiacakes.ms.entity.CategoryEntity;
import com.claudiacakes.ms.mapper.CakeMapper;
import com.claudiacakes.ms.mapper.CategoryMapper;
import com.claudiacakes.ms.repository.CakeRepository;
import java.net.URI;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class CakeServiceTest {

    @Mock
    private CakeRepository cakeRepository;

    private CakeService cakeService;

    @BeforeEach
    void setUp() {
        AppProperties properties = new AppProperties(
                new AppProperties.Media("https://media.claudiacakes.site"),
                new AppProperties.Cors(List.of("http://localhost:3000")),
                null);
        CakeMapper cakeMapper = new CakeMapper(new CategoryMapper(), properties);
        cakeService = new CakeService(cakeRepository, cakeMapper);
    }

    @Test
    void listCakes_withoutCategories_preservesOrderedIdsAndBuildsPublicUrl() {
        PageRequest pageable = PageRequest.of(0, 9);
        CategoryEntity birthday = new CategoryEntity(1L, "Cumpleaños", "Cumpleaños 🎂");
        OffsetDateTime publishedAt = OffsetDateTime.of(2026, 5, 2, 10, 0, 0, 0, ZoneOffset.UTC);

        CakeEntity cake2 = new CakeEntity(
                2L, "Torta Segunda", publishedAt.minusDays(1), "cakes/torta-2.webp", 2.0, Set.of(birthday));
        CakeEntity cake1 =
                new CakeEntity(1L, "Torta Primera", publishedAt, "cakes/torta-1.webp", 1.0, Set.of(birthday));

        when(cakeRepository.findAllIdsOrdered(pageable)).thenReturn(new PageImpl<>(List.of(1L, 2L), pageable, 2));
        when(cakeRepository.findAllWithCategoriesByIdIn(List.of(1L, 2L))).thenReturn(List.of(cake2, cake1));

        CakePageResponse result = cakeService.listCakes(0, 9, null);

        assertThat(result.getPage()).isZero();
        assertThat(result.getSize()).isEqualTo(9);
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.getHasNext()).isFalse();
        assertThat(result.getHasPrevious()).isFalse();
        assertThat(result.getItems()).hasSize(2);
        assertThat(result.getItems().get(0).getId()).isEqualTo(1L);
        assertThat(result.getItems().get(0).getDisplayOrder()).isEqualTo(1.0);
        assertThat(result.getItems().get(0).getPublishedAt()).isEqualTo(publishedAt);
        assertThat(result.getItems().get(0).getImageUrl())
                .isEqualTo(URI.create("https://media.claudiacakes.site/cakes/torta-1.webp"));
        assertThat(result.getItems().get(1).getId()).isEqualTo(2L);
    }

    @Test
    void listCakes_withCategoryFilter_emptyResultSkipsSecondQuery() {
        PageRequest pageable = PageRequest.of(0, 9);
        List<Long> categoryIds = List.of(99L);

        when(cakeRepository.findIdsByCategoryIdsOrdered(categoryIds, pageable))
                .thenReturn(new PageImpl<>(List.of(), pageable, 0));

        CakePageResponse result = cakeService.listCakes(0, 9, categoryIds);

        assertThat(result.getItems()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
        verify(cakeRepository).findIdsByCategoryIdsOrdered(categoryIds, pageable);
        verifyNoMoreInteractions(cakeRepository);
    }
}
