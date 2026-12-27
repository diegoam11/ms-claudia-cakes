package com.claudiacakes.ms.service;

import com.claudiacakes.ms.client.EmailNotificationClient;
import com.claudiacakes.ms.config.AsyncConfig;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class NotificationDispatcher {

    private final EmailNotificationClient emailNotificationClient;

    public NotificationDispatcher(EmailNotificationClient emailNotificationClient) {
        this.emailNotificationClient = emailNotificationClient;
    }

    @Async(AsyncConfig.NOTIFICATION_EXECUTOR)
    public void dispatchWhatsappClickEmail() {
        emailNotificationClient.sendWhatsappClickEmail();
    }
}
