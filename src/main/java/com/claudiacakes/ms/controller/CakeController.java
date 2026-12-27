package com.claudiacakes.ms.controller;

import com.claudiacakes.ms.api.CakesApi;
import com.claudiacakes.ms.api.dto.CakePageResponse;
import com.claudiacakes.ms.service.CakeService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CakeController implements CakesApi {

    private final CakeService cakeService;

    public CakeController(CakeService cakeService) {
        this.cakeService = cakeService;
    }

    @Override
    public ResponseEntity<CakePageResponse> listCakes(Integer page, Integer size, List<Long> categoryIds) {
        return ResponseEntity.ok(cakeService.listCakes(page, size, categoryIds));
    }
}
