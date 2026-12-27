package com.claudiacakes.ms.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.claudiacakes.ms.api.dto.NotificationAcceptedResponse;
import com.claudiacakes.ms.exception.TooManyRequestsException;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-05-10T15:30:00Z");

    @Mock
    private WhatsappClickRateLimiter rateLimiter;

    @Mock
    private NotificationDispatcher notificationDispatcher;

    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
        notificationService = new NotificationService(rateLimiter, notificationDispatcher, fixedClock);
    }

    @Test
    void registerWhatsappClick_whenAllowed_dispatchesEmailAndReturnsAccepted() {
        when(rateLimiter.tryAcquire("203.0.113.10")).thenReturn(WhatsappClickRateLimiter.RateLimitResult.permit());

        NotificationAcceptedResponse response = notificationService.registerWhatsappClick("203.0.113.10");

        assertThat(response.getStatus()).isEqualTo(NotificationAcceptedResponse.StatusEnum.ACCEPTED);
        assertThat(response.getAcceptedAt()).isEqualTo(OffsetDateTime.ofInstant(FIXED_INSTANT, ZoneOffset.UTC));
        verify(notificationDispatcher).dispatchWhatsappClickEmail();
    }

    @Test
    void registerWhatsappClick_whenRateLimited_throwsTooManyRequestsAndDoesNotDispatch() {
        when(rateLimiter.tryAcquire("203.0.113.10")).thenReturn(WhatsappClickRateLimiter.RateLimitResult.reject(42L));

        assertThatThrownBy(() -> notificationService.registerWhatsappClick("203.0.113.10"))
                .isInstanceOf(TooManyRequestsException.class)
                .extracting(ex -> ((TooManyRequestsException) ex).getRetryAfterSeconds())
                .isEqualTo(42L);

        verifyNoInteractions(notificationDispatcher);
    }
}
