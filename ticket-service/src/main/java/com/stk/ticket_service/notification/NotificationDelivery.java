package com.stk.ticket_service.notification;

import java.net.URI;
import java.net.http.HttpClient;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class NotificationDelivery {
    private static final Logger log = LoggerFactory.getLogger(NotificationDelivery.class);
    private final TicketEventRepository events;
    private final RestClient client;

    public NotificationDelivery(TicketEventRepository events,
            @Value("${helpdesk.notifications.url}") URI url,
            @Value("${helpdesk.notifications.delivery-key}") String key) {
        if (key.isBlank() || key.length() < 32) throw new IllegalStateException("Configure NOTIFICATION_DELIVERY_KEY");
        this.events = events;
        var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(5));
        client = RestClient.builder().baseUrl(url.toString()).requestFactory(factory)
                .defaultHeader("X-Delivery-Key", key).build();
    }

    @Scheduled(fixedDelayString = "${helpdesk.notifications.delay-ms:2000}")
    public void deliver() {
        for (TicketEvent event : events.findTop50ByOrderByOccurredAtAscIdAsc()) {
            try {
                client.post().uri("/internal/ticket-events").body(event).retrieve().toBodilessEntity();
            } catch (RestClientException failure) {
                log.warn("Notification {} pending delivery ({})", event.getId(), failure.getClass().getSimpleName());
                return;
            }
            events.deleteById(event.getId());
        }
    }
}
