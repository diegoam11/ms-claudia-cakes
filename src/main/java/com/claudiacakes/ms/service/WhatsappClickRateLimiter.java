package com.claudiacakes.ms.service;

import com.claudiacakes.ms.config.AppProperties;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class WhatsappClickRateLimiter {

    private static final int MAX_TRACKED_KEYS = 1_000;

    private final int maxRequests;
    private final Duration window;
    private final Clock clock;
    private final ConcurrentHashMap<String, Deque<Instant>> requestTimestamps = new ConcurrentHashMap<>();

    public WhatsappClickRateLimiter(AppProperties appProperties, Clock clock) {
        AppProperties.Notifications.RateLimit config =
                appProperties.notifications().rateLimit();
        this.maxRequests = Math.max(1, config.maxRequests());
        this.window = Duration.ofSeconds(Math.max(1, config.windowSeconds()));
        this.clock = clock;
    }

    public RateLimitResult tryAcquire(String clientKey) {
        String key = (clientKey == null || clientKey.isBlank()) ? "unknown" : clientKey;
        Instant now = clock.instant();
        Instant windowStart = now.minus(window);

        if (requestTimestamps.size() > MAX_TRACKED_KEYS) {
            evictExpiredEntries(windowStart);
        }

        Deque<Instant> timestamps = requestTimestamps.computeIfAbsent(key, ignored -> new ArrayDeque<>());
        synchronized (timestamps) {
            pruneExpired(timestamps, windowStart);

            if (timestamps.size() >= maxRequests) {
                Instant oldest = timestamps.peekFirst();
                long retryAfterSeconds =
                        Math.max(1L, Duration.between(now, oldest.plus(window)).toSeconds() + 1L);
                return RateLimitResult.reject(retryAfterSeconds);
            }

            timestamps.addLast(now);
            return RateLimitResult.permit();
        }
    }

    private void pruneExpired(Deque<Instant> timestamps, Instant windowStart) {
        while (!timestamps.isEmpty() && !timestamps.peekFirst().isAfter(windowStart)) {
            timestamps.pollFirst();
        }
    }

    private void evictExpiredEntries(Instant windowStart) {
        requestTimestamps.forEach((key, deque) -> {
            synchronized (deque) {
                pruneExpired(deque, windowStart);
                if (deque.isEmpty()) {
                    requestTimestamps.remove(key, deque);
                }
            }
        });
    }

    public record RateLimitResult(boolean allowed, long retryAfterSeconds) {

        public static RateLimitResult permit() {
            return new RateLimitResult(true, 0L);
        }

        public static RateLimitResult reject(long retryAfterSeconds) {
            return new RateLimitResult(false, retryAfterSeconds);
        }
    }
}
