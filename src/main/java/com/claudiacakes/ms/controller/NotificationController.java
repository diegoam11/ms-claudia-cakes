package com.claudiacakes.ms.controller;

import com.claudiacakes.ms.api.NotificationsApi;
import com.claudiacakes.ms.api.dto.NotificationAcceptedResponse;
import com.claudiacakes.ms.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NotificationController implements NotificationsApi {

    private final NotificationService notificationService;
    private final ClientIpResolver clientIpResolver;

    public NotificationController(NotificationService notificationService, ClientIpResolver clientIpResolver) {
        this.notificationService = notificationService;
        this.clientIpResolver = clientIpResolver;
    }

    @Override
    public ResponseEntity<NotificationAcceptedResponse> createWhatsappClickNotification() {
        String clientIp = clientIpResolver.resolveCurrentClientIp();
        NotificationAcceptedResponse response = notificationService.registerWhatsappClick(clientIp);
        return ResponseEntity.accepted().body(response);
    }
}
