package cz.qplay.api.mailbox;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MailboxMessageJpaRepository extends JpaRepository<MailboxMessage, Long> {
    List<MailboxMessage> findByRecipientUuidOrderByCreatedAtDesc(String recipientUuid);

    long countByRecipientUuidAndReadAtIsNull(String recipientUuid);
}
