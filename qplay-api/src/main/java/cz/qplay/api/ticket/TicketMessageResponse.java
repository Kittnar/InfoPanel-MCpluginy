package cz.qplay.api.ticket;

import lombok.Builder;

import java.time.Instant;

@Builder
public record TicketMessageResponse(
        Long id,
        String authorUuid,
        String authorNick,
        boolean staff,
        String message,
        Instant createdAt
) {
}
