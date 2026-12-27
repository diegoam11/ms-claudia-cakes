package com.claudiacakes.ms.client;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.claudiacakes.ms.config.AppProperties;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class ResendEmailNotificationClientTest {

    @Test
    void sendWhatsappClickEmail_whenEnabled_sendsExpectedResendRequest() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://api.resend.com");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        server.expect(requestTo("https://api.resend.com/emails"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer re_live_test"))
                .andExpect(jsonPath("$.from").value("Claudia Cakes <notificaciones@claudiacakes.site>"))
                .andExpect(jsonPath("$.to[0]").value("owner@claudiacakes.site"))
                .andExpect(jsonPath("$.subject").value("Alguien hizo click en WhatsApp - Claudia Cakes"))
                .andRespond(withSuccess("{\"id\":\"email_123\"}", MediaType.APPLICATION_JSON));

        ResendEmailNotificationClient client = new ResendEmailNotificationClient(builder.build(), buildProps(true));
        client.sendWhatsappClickEmail();

        server.verify();
    }

    @Test
    void sendWhatsappClickEmail_whenDisabled_doesNotCallExternalApi() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://api.resend.com");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        ResendEmailNotificationClient client = new ResendEmailNotificationClient(builder.build(), buildProps(false));
        client.sendWhatsappClickEmail();

        server.verify();
    }

    @Test
    void sendWhatsappClickEmail_whenResendReturns500_handlesErrorGracefully() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://api.resend.com");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        server.expect(requestTo("https://api.resend.com/emails"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withServerError());

        ResendEmailNotificationClient client = new ResendEmailNotificationClient(builder.build(), buildProps(true));
        client.sendWhatsappClickEmail();

        server.verify();
    }

    private AppProperties buildProps(boolean enabled) {
        return new AppProperties(
                new AppProperties.Media("https://media.claudiacakes.site"),
                new AppProperties.Cors(List.of("http://localhost:3000")),
                new AppProperties.Notifications(
                        new AppProperties.Notifications.Resend(
                                enabled,
                                "https://api.resend.com",
                                "re_live_test",
                                "Claudia Cakes <notificaciones@claudiacakes.site>",
                                List.of("owner@claudiacakes.site")),
                        new AppProperties.Notifications.RateLimit(3, 60)));
    }
}
