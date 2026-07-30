package cz.qplay.api.ticket;

import lombok.Builder;

import java.time.Instant;

@Builder
public record TicketResponse(
        Long id,
        String playerUuid,
        String playerNick,
        String subject,
        String category,
        String status,
        String assignedStaffUuid,
        String assignedStaffNick,
        Integer rating,
        String ratingComment,
        Instant createdAt,
        Instant updatedAt,
        Instant closedAt
) {
}
