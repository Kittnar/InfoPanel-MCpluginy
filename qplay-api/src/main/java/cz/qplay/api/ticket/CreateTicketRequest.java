package cz.qplay.api.ticket;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
        @NotBlank @Size(max = 120) String subject,
        @NotBlank @Size(max = 32) String category,
        @NotBlank String message
) {
}
