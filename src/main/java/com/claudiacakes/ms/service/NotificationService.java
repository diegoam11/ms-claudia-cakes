package com.claudiacakes.ms.service;

import com.claudiacakes.ms.api.dto.NotificationAcceptedResponse;
import com.claudiacakes.ms.exception.TooManyRequestsException;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final WhatsappClickRateLimiter rateLimiter;
    private final NotificationDispatcher notificationDispatcher;
    private final Clock clock;

    public NotificationService(
            WhatsappClickRateLimiter rateLimiter, NotificationDispatcher notificationDispatcher, Clock clock) {
        this.rateLimiter = rateLimiter;
        this.notificationDispatcher = notificationDispatcher;
        this.clock = clock;
    }

    public NotificationAcceptedResponse registerWhatsappClick(String clientIp) {
        WhatsappClickRateLimiter.RateLimitResult result = rateLimiter.tryAcquire(clientIp);
        if (!result.allowed()) {
            throw new TooManyRequestsException(
                    "Rate limit exceeded for WhatsApp click notifications", result.retryAfterSeconds());
        }

        notificationDispatcher.dispatchWhatsappClickEmail();

        return new NotificationAcceptedResponse(
                NotificationAcceptedResponse.StatusEnum.ACCEPTED, OffsetDateTime.now(clock.withZone(ZoneOffset.UTC)));
    }
}
