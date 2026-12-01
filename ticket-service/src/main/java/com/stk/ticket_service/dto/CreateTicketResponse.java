package com.stk.ticket_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.FutureOrPresent;
import java.time.LocalDate;

public record CreateTicketResponse(
	@NotBlank @Size(max = 100) @Pattern(regexp = "^[a-zA-Z0-9\\s]+$", message = "Title can only contain letters, numbers, and spaces") String title,
	@Size(max = 255) String description,
	@Pattern(regexp = "OPEN|IN_PROGRESS|RESOLVED|CLOSED", message = "Status is invalid") String status,
	@Size(max = 100) String department,
	@Size(max = 120) String assignedTo,
	@FutureOrPresent LocalDate dueDate,
	@Pattern(regexp = "LOW|MEDIUM|HIGH|URGENT", message = "Priority is invalid") String priority
) {
}
