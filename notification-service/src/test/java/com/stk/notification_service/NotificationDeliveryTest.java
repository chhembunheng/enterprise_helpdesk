package com.stk.notification_service;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class NotificationDeliveryTest {
    @Autowired NotificationController controller;
    @Value("${helpdesk.notifications.delivery-key}") String key;

    private Jwt user(UUID id) {
        return Jwt.withTokenValue("test").header("alg", "HS256").subject(id.toString()).build();
    }

    @Test
    void deliveryRetriesProduceOneOwnerScopedNotification() {
        UUID owner = UUID.randomUUID();
        var event = new NotificationController.TicketEvent(UUID.randomUUID(), owner, UUID.randomUUID(),
                "Printer", "deleted", Instant.now());
        assertThrows(ResponseStatusException.class, () -> controller.receive("", event));
        controller.receive(key, event);
        controller.receive(key, event);
        var feed = controller.list(user(owner));
        assertEquals(1, feed.size());
        assertEquals(event.id(), feed.getFirst().id());
        assertEquals("deleted", feed.getFirst().action());
        assertTrue(controller.list(user(UUID.randomUUID())).isEmpty());
    }
}
