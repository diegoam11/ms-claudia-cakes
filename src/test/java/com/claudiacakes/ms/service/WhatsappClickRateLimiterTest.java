package com.claudiacakes.ms.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.claudiacakes.ms.config.AppProperties;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

class WhatsappClickRateLimiterTest {

    @Test
    void tryAcquire_allowsUpToLimitThenBlocksUntilWindowExpires() {
        MutableClock clock = new MutableClock(Instant.parse("2026-05-10T12:00:00Z"));
        WhatsappClickRateLimiter limiter = createLimiter(2, 60, clock);

        assertThat(limiter.tryAcquire("203.0.113.10").allowed()).isTrue();
        assertThat(limiter.tryAcquire("203.0.113.10").allowed()).isTrue();

        WhatsappClickRateLimiter.RateLimitResult blocked = limiter.tryAcquire("203.0.113.10");
        assertThat(blocked.allowed()).isFalse();
        assertThat(blocked.retryAfterSeconds()).isBetween(1L, 61L);

        // Independent IP is still allowed
        assertThat(limiter.tryAcquire("203.0.113.11").allowed()).isTrue();

        // Advance past the 60-second window
        clock.advanceSeconds(61);
        assertThat(limiter.tryAcquire("203.0.113.10").allowed()).isTrue();
    }

    private WhatsappClickRateLimiter createLimiter(int maxRequests, long windowSeconds, Clock clock) {
        AppProperties properties = new AppProperties(
                new AppProperties.Media("https://media.example.com"),
                new AppProperties.Cors(List.of("http://localhost:3000")),
                new AppProperties.Notifications(
                        new AppProperties.Notifications.Resend(
                                false, "https://api.resend.com", "key", "from@example.com", List.of("to@example.com")),
                        new AppProperties.Notifications.RateLimit(maxRequests, windowSeconds)));
        return new WhatsappClickRateLimiter(properties, clock);
    }

    private static final class MutableClock extends Clock {
        private Instant current;

        private MutableClock(Instant initial) {
            this.current = initial;
        }

        void advanceSeconds(long seconds) {
            this.current = this.current.plusSeconds(seconds);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return current;
        }
    }
}
