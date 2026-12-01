package com.stk.ticket_service.dto;

import java.time.LocalDate;

public record TicketResponse(
    String id,
    String title,
    String description,
    String status,
    String department,
    String assignedTo,
    LocalDate dueDate,
    String priority
) { }
