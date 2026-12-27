package com.claudiacakes.ms.client;

import com.claudiacakes.ms.config.AppProperties;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ResendEmailNotificationClient implements EmailNotificationClient {

    private static final Logger log = LoggerFactory.getLogger(ResendEmailNotificationClient.class);

    private static final String WHATSAPP_CLICK_SUBJECT = "Alguien hizo click en WhatsApp - Claudia Cakes";
    private static final String WHATSAPP_CLICK_BODY =
            "Un visitante hizo click en el botón de WhatsApp en claudiacakes.site.";

    private final RestClient resendRestClient;
    private final AppProperties appProperties;

    public ResendEmailNotificationClient(
            @Qualifier("resendRestClient") RestClient resendRestClient, AppProperties appProperties) {
        this.resendRestClient = resendRestClient;
        this.appProperties = appProperties;
    }

    @Override
    public void sendWhatsappClickEmail() {
        AppProperties.Notifications.Resend resend =
                appProperties.notifications().resend();

        if (!resend.enabled()) {
            log.info("Resend notifications disabled; skipping WhatsApp click email");
            return;
        }

        List<String> recipients = resend.recipients() == null
                ? List.of()
                : resend.recipients().stream()
                        .map(String::trim)
                        .filter(s -> !s.isBlank())
                        .toList();

        if (recipients.isEmpty()) {
            log.warn("No email recipients configured; skipping WhatsApp click email");
            return;
        }

        ResendEmailRequest payload =
                new ResendEmailRequest(resend.from(), recipients, WHATSAPP_CLICK_SUBJECT, WHATSAPP_CLICK_BODY);

        try {
            resendRestClient
                    .post()
                    .uri("/emails")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + resend.apiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
            log.info("WhatsApp click notification email sent to {} recipient(s)", recipients.size());
        } catch (RestClientException ex) {
            log.error("Failed to send WhatsApp click notification email via Resend", ex);
        }
    }

    private record ResendEmailRequest(String from, List<String> to, String subject, String text) {}
}
