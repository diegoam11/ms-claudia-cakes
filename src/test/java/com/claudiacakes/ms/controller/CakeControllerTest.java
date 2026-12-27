package com.claudiacakes.ms.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.claudiacakes.ms.api.dto.CakePageResponse;
import com.claudiacakes.ms.api.dto.CakeResponse;
import com.claudiacakes.ms.api.dto.CategoryResponse;
import com.claudiacakes.ms.exception.GlobalExceptionHandler;
import com.claudiacakes.ms.service.CakeService;
import java.net.URI;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = CakeController.class)
@Import(GlobalExceptionHandler.class)
class CakeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CakeService cakeService;

    @Test
    void listCakes_returns200WithPaginationAndCategories() throws Exception {
        CategoryResponse category = new CategoryResponse(1L, "Cumpleaños", "Cumpleaños 🎂");
        CakeResponse cake = new CakeResponse(
                        10L,
                        "Torta Floral Vintage",
                        URI.create("https://media.claudiacakes.site/cakes/torta-floral.webp"),
                        List.of(category))
                .displayOrder(1.0);
        CakePageResponse pageResponse = new CakePageResponse(List.of(cake), 0, 9, 1L, 1, false, false);

        when(cakeService.listCakes(0, 9, List.of(1L))).thenReturn(pageResponse);

        mockMvc.perform(get("/api/v1/cakes").param("categoryIds", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].name").value("Torta Floral Vintage"))
                .andExpect(jsonPath("$.items[0].displayOrder").value(1.0))
                .andExpect(jsonPath("$.items[0].imageUrl")
                        .value("https://media.claudiacakes.site/cakes/torta-floral.webp"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void listCakes_withNegativePage_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/cakes").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/v1/cakes"));
    }
}
