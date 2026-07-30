package cz.qplay.api.ticket;

import jakarta.validation.constraints.NotBlank;

public record ReplyTicketRequest(@NotBlank String message) {
}
