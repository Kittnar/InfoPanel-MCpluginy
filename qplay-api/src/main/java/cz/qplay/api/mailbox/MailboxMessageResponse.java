package cz.qplay.api.mailbox;

import lombok.Builder;

import java.time.Instant;

@Builder
public record MailboxMessageResponse(
        Long id,
        String senderNick,
        String subject,
        String body,
        Instant createdAt,
        Instant readAt,
        boolean read
) {
}
