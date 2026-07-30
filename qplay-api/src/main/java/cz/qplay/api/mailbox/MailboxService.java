package cz.qplay.api.mailbox;

import cz.qplay.api.domain.Player;
import cz.qplay.api.exception.ApiException;
import cz.qplay.api.repository.PlayerJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/** Interní schránka - systémové i staff zprávy hráčům (sekce "Zprávy"). */
@Service
public class MailboxService {

    private static final String SYSTEM_SENDER_LABEL = "Systém";

    private final MailboxMessageJpaRepository messages;
    private final PlayerJpaRepository players;

    public MailboxService(MailboxMessageJpaRepository messages, PlayerJpaRepository players) {
        this.messages = messages;
        this.players = players;
    }

    @Transactional(readOnly = true)
    public List<MailboxMessageResponse> inbox(String playerUuid) {
        return messages.findByRecipientUuidOrderByCreatedAtDesc(playerUuid).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount(String playerUuid) {
        return messages.countByRecipientUuidAndReadAtIsNull(playerUuid);
    }

    @Transactional
    public void markRead(Long messageId, String playerUuid) {
        MailboxMessage message = messages.findById(messageId)
                .orElseThrow(() -> ApiException.notFound("Zpráva nenalezena."));
        if (!message.getRecipientUuid().equals(playerUuid)) {
            throw ApiException.notFound("Zpráva nenalezena.");
        }
        if (message.getReadAt() == null) {
            message.setReadAt(Instant.now());
            messages.save(message);
        }
    }

    @Transactional
    public void send(String senderUuidOrNull, String recipientNick, String subject, String body) {
        Player recipient = players.findByNickIgnoreCase(recipientNick.trim())
                .orElseThrow(() -> ApiException.notFound("Hráč s nickem '" + recipientNick + "' neexistuje."));

        messages.save(MailboxMessage.builder()
                .recipientUuid(recipient.getUuid())
                .senderUuid(senderUuidOrNull)
                .subject(subject.trim())
                .body(body.trim())
                .createdAt(Instant.now())
                .build());
    }

    private MailboxMessageResponse toResponse(MailboxMessage m) {
        String senderNick = m.getSenderUuid() == null
                ? SYSTEM_SENDER_LABEL
                : players.findById(m.getSenderUuid()).map(Player::getNick).orElse(SYSTEM_SENDER_LABEL);

        return MailboxMessageResponse.builder()
                .id(m.getId())
                .senderNick(senderNick)
                .subject(m.getSubject())
                .body(m.getBody())
                .createdAt(m.getCreatedAt())
                .readAt(m.getReadAt())
                .read(m.getReadAt() != null)
                .build();
    }
}
