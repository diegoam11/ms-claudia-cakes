package com.claudiacakes.ms.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.claudiacakes.ms.api.dto.NotificationAcceptedResponse;
import com.claudiacakes.ms.exception.GlobalExceptionHandler;
import com.claudiacakes.ms.exception.TooManyRequestsException;
import com.claudiacakes.ms.service.NotificationService;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = NotificationController.class)
@Import({GlobalExceptionHandler.class, ClientIpResolver.class})
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationService notificationService;

    @Test
    void createWhatsappClickNotification_returns202Accepted() throws Exception {
        OffsetDateTime acceptedAt = OffsetDateTime.of(2026, 5, 10, 15, 30, 0, 0, ZoneOffset.UTC);
        when(notificationService.registerWhatsappClick("203.0.113.10"))
                .thenReturn(
                        new NotificationAcceptedResponse(NotificationAcceptedResponse.StatusEnum.ACCEPTED, acceptedAt));

        mockMvc.perform(post("/api/v1/notifications/whatsapp-clicks").with(req -> {
                    req.setRemoteAddr("203.0.113.10");
                    return req;
                }))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.acceptedAt").value("2026-05-10T15:30:00Z"));
    }

    @Test
    void createWhatsappClickNotification_whenRateLimited_returns429WithRetryAfter() throws Exception {
        when(notificationService.registerWhatsappClick("203.0.113.10"))
                .thenThrow(new TooManyRequestsException("Rate limit exceeded", 45L));

        mockMvc.perform(post("/api/v1/notifications/whatsapp-clicks").with(req -> {
                    req.setRemoteAddr("203.0.113.10");
                    return req;
                }))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().string("Retry-After", "45"))
                .andExpect(jsonPath("$.status").value(429))
                .andExpect(jsonPath("$.path").value("/api/v1/notifications/whatsapp-clicks"));
    }
}
