package cz.qplay.api.ticket;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketMessageJpaRepository extends JpaRepository<TicketMessage, Long> {

    List<TicketMessage> findByTicketIdOrderByCreatedAtAsc(Long ticketId);
}
