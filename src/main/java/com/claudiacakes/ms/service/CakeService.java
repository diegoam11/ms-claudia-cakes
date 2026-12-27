package com.claudiacakes.ms.service;

import com.claudiacakes.ms.api.dto.CakePageResponse;
import com.claudiacakes.ms.api.dto.CakeResponse;
import com.claudiacakes.ms.entity.CakeEntity;
import com.claudiacakes.ms.mapper.CakeMapper;
import com.claudiacakes.ms.repository.CakeRepository;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CakeService {

    private final CakeRepository cakeRepository;
    private final CakeMapper cakeMapper;

    public CakeService(CakeRepository cakeRepository, CakeMapper cakeMapper) {
        this.cakeRepository = cakeRepository;
        this.cakeMapper = cakeMapper;
    }

    @Transactional(readOnly = true)
    public CakePageResponse listCakes(int page, int size, List<Long> categoryIds) {
        PageRequest pageable = PageRequest.of(page, size);

        Page<Long> idPage = (categoryIds == null || categoryIds.isEmpty())
                ? cakeRepository.findAllIdsOrdered(pageable)
                : cakeRepository.findIdsByCategoryIdsOrdered(categoryIds, pageable);

        List<CakeResponse> items;
        if (idPage.isEmpty()) {
            items = List.of();
        } else {
            List<Long> orderedIds = idPage.getContent();
            Map<Long, CakeEntity> cakesById = cakeRepository.findAllWithCategoriesByIdIn(orderedIds).stream()
                    .collect(Collectors.toMap(CakeEntity::getId, Function.identity()));

            items = orderedIds.stream()
                    .map(cakesById::get)
                    .filter(Objects::nonNull)
                    .map(cakeMapper::toResponse)
                    .toList();
        }

        return new CakePageResponse(
                items,
                idPage.getNumber(),
                idPage.getSize(),
                idPage.getTotalElements(),
                idPage.getTotalPages(),
                idPage.hasNext(),
                idPage.hasPrevious());
    }
}
