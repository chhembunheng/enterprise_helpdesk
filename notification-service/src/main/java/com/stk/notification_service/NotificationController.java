package com.stk.notification_service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class NotificationController {
    record TicketEvent(@NotNull UUID id, @NotNull UUID ownerId, @NotNull UUID ticketId,
                       @NotBlank @Size(max = 255) String title,
                       @NotNull @Pattern(regexp = "created|updated|deleted") String action,
                       @NotNull Instant occurredAt) {}
    record Notification(UUID id, UUID ticketId, String title, String action, Instant occurredAt) {}

    private final JdbcTemplate db;
    private final byte[] deliveryKey;

    public NotificationController(JdbcTemplate db, @Value("${helpdesk.notifications.delivery-key}") String key) {
        if (key.isBlank() || key.length() < 32) throw new IllegalStateException("Configure NOTIFICATION_DELIVERY_KEY");
        this.db = db;
        deliveryKey = key.getBytes(StandardCharsets.UTF_8);
    }

    @PostMapping("/internal/ticket-events")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void receive(@RequestHeader(value = "X-Delivery-Key", defaultValue = "") String supplied,
                        @Valid @RequestBody TicketEvent event) {
        if (!MessageDigest.isEqual(deliveryKey, supplied.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        db.update("""
            INSERT INTO ticket_notifications (id, owner_id, ticket_id, title, action, occurred_at)
            VALUES (?, ?, ?, ?, ?, ?) ON CONFLICT (id) DO NOTHING
            """, event.id(), event.ownerId(), event.ticketId(), event.title(), event.action(), Timestamp.from(event.occurredAt()));
    }

    @GetMapping("/notifications")
    public List<Notification> list(@AuthenticationPrincipal Jwt jwt) {
        return db.query("""
            SELECT id, ticket_id, title, action, occurred_at FROM ticket_notifications
            WHERE owner_id = ? ORDER BY occurred_at DESC, id DESC LIMIT 50
            """, (row, index) -> new Notification(row.getObject("id", UUID.class), row.getObject("ticket_id", UUID.class),
                row.getString("title"), row.getString("action"), row.getTimestamp("occurred_at").toInstant()),
                UUID.fromString(jwt.getSubject()));
    }
}
