package com.claudiacakes.ms.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Media media, Cors cors, Notifications notifications) {

    public record Media(String publicBaseUrl) {
        public String buildPublicUrl(String imageKey) {
            if (imageKey == null || imageKey.isBlank()) {
                return "";
            }
            if (imageKey.startsWith("http://") || imageKey.startsWith("https://")) {
                return imageKey;
            }
            String base = publicBaseUrl != null ? publicBaseUrl.replaceAll("/+$", "") : "";
            String key = imageKey.replaceAll("^/+", "");
            return base + "/" + key;
        }
    }

    public record Cors(List<String> allowedOrigins) {}

    public record Notifications(Resend resend, RateLimit rateLimit) {

        public record Resend(boolean enabled, String baseUrl, String apiKey, String from, List<String> recipients) {}

        public record RateLimit(int maxRequests, long windowSeconds) {}
    }
}
