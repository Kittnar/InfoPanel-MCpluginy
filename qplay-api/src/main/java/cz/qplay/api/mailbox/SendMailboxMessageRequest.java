package cz.qplay.api.mailbox;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendMailboxMessageRequest(
        @NotBlank String recipientNick,
        @NotBlank @Size(max = 120) String subject,
        @NotBlank String body
) {
}
