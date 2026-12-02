package com.stk.ticket_service.notification;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ticket_notification_outbox", indexes = @Index(columnList = "occurredAt"))
public class TicketEvent {
    @Id private UUID id;
    private UUID ownerId;
    private UUID ticketId;
    private String title;
    private String action;
    private Instant occurredAt;

    protected TicketEvent() {}

    public TicketEvent(UUID ownerId, UUID ticketId, String title, String action) {
        this.id = UUID.randomUUID();
        this.ownerId = ownerId;
        this.ticketId = ticketId;
        this.title = title;
        this.action = action;
        this.occurredAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getOwnerId() { return ownerId; }
    public UUID getTicketId() { return ticketId; }
    public String getTitle() { return title; }
    public String getAction() { return action; }
    public Instant getOccurredAt() { return occurredAt; }
}
