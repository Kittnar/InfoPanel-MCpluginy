package cz.qplay.api.ticket;

import lombok.Builder;

import java.util.List;

/** Detail ticketu i s celým vláknem zpráv - obrazovka detailu ticketu. */
@Builder
public record TicketThreadResponse(
        TicketResponse ticket,
        List<TicketMessageResponse> messages
) {
}
