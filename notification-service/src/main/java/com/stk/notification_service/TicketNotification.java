package com.stk.notification_service;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ticket_notifications", indexes = @Index(columnList = "ownerId, occurredAt"))
class TicketNotification {
    @Id private UUID id;
    private UUID ownerId;
    private UUID ticketId;
    private String title;
    private String action;
    private Instant occurredAt;
}
