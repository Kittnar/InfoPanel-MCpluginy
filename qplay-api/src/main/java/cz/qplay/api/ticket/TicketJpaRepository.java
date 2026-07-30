package cz.qplay.api.ticket;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketJpaRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByPlayerUuidOrderByCreatedAtDesc(String playerUuid);

    List<Ticket> findAllByOrderByCreatedAtDesc();

    List<Ticket> findByStatusOrderByCreatedAtDesc(String status);
}
