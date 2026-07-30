package cz.qplay.api.ticket;

import cz.qplay.api.domain.AuditLog;
import cz.qplay.api.domain.Player;
import cz.qplay.api.exception.ApiException;
import cz.qplay.api.repository.AuditLogJpaRepository;
import cz.qplay.api.repository.PlayerJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Podpora - tickety hráčů a jejich obsluha staffem (obrazovky "Vytvořit
 * ticket", "Mé tickety", "Tickety - Admin"). Stejné tabulky využívá i příkaz
 * {@code /ticket} v herním pluginu pro rychlé založení ticketu ze hry.
 */
@Service
public class TicketService {

    private static final String STATUS_OPEN = "OPEN";
    private static final String STATUS_ANSWERED = "ANSWERED";
    private static final String STATUS_CLOSED = "CLOSED";

    private final TicketJpaRepository tickets;
    private final TicketMessageJpaRepository messages;
    private final PlayerJpaRepository players;
    private final AuditLogJpaRepository auditLog;

    public TicketService(TicketJpaRepository tickets, TicketMessageJpaRepository messages,
                          PlayerJpaRepository players, AuditLogJpaRepository auditLog) {
        this.tickets = tickets;
        this.messages = messages;
        this.players = players;
        this.auditLog = auditLog;
    }

    @Transactional
    public TicketResponse create(String playerUuid, String subject, String category, String firstMessage) {
        Instant now = Instant.now();
        Ticket ticket = Ticket.builder()
                .playerUuid(playerUuid)
                .subject(subject)
                .category(category)
                .status(STATUS_OPEN)
                .createdAt(now)
                .updatedAt(now)
                .build();
        tickets.save(ticket);

        messages.save(TicketMessage.builder()
                .ticketId(ticket.getId())
                .authorUuid(playerUuid)
                .staff(false)
                .message(firstMessage)
                .createdAt(now)
                .build());

        auditLog.save(AuditLog.builder()
                .playerUuid(playerUuid)
                .action("TICKET_CREATED")
                .detail("#" + ticket.getId() + " - " + subject)
                .createdAt(now)
                .build());

        return toResponse(ticket, nickCache());
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> listForPlayer(String playerUuid) {
        Map<String, String> cache = nickCache();
        return tickets.findByPlayerUuidOrderByCreatedAtDesc(playerUuid).stream()
                .map(t -> toResponse(t, cache))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> listAll(String status) {
        Map<String, String> cache = nickCache();
        List<Ticket> rows = status == null || status.isBlank()
                ? tickets.findAllByOrderByCreatedAtDesc()
                : tickets.findByStatusOrderByCreatedAtDesc(status.trim().toUpperCase());
        return rows.stream().map(t -> toResponse(t, cache)).toList();
    }

    @Transactional(readOnly = true)
    public TicketThreadResponse getThread(Long ticketId, String callerUuid, boolean callerIsStaff) {
        Ticket ticket = requireTicket(ticketId);
        requireAccess(ticket, callerUuid, callerIsStaff);

        Map<String, String> cache = nickCache();
        List<TicketMessageResponse> thread = messages.findByTicketIdOrderByCreatedAtAsc(ticketId).stream()
                .map(m -> toMessageResponse(m, cache))
                .toList();

        return TicketThreadResponse.builder()
                .ticket(toResponse(ticket, cache))
                .messages(thread)
                .build();
    }

    @Transactional
    public TicketResponse reply(Long ticketId, String authorUuid, boolean isStaff, String message) {
        Ticket ticket = requireTicket(ticketId);
        requireAccess(ticket, authorUuid, isStaff);

        if (STATUS_CLOSED.equals(ticket.getStatus())) {
            throw ApiException.conflict("Ticket je uzavřený, nelze do něj odpovídat.");
        }

        Instant now = Instant.now();
        messages.save(TicketMessage.builder()
                .ticketId(ticketId)
                .authorUuid(authorUuid)
                .staff(isStaff)
                .message(message)
                .createdAt(now)
                .build());

        if (isStaff && STATUS_OPEN.equals(ticket.getStatus())) {
            ticket.setStatus(STATUS_ANSWERED);
        } else if (!isStaff && STATUS_ANSWERED.equals(ticket.getStatus())) {
            ticket.setStatus(STATUS_OPEN);
        }
        ticket.setUpdatedAt(now);
        tickets.save(ticket);

        auditLog.save(AuditLog.builder()
                .playerUuid(ticket.getPlayerUuid())
                .action("TICKET_REPLY")
                .detail("#" + ticket.getId() + (isStaff ? " (staff)" : ""))
                .createdAt(now)
                .build());

        return toResponse(ticket, nickCache());
    }

    @Transactional
    public TicketResponse assign(Long ticketId, String staffUuid) {
        Ticket ticket = requireTicket(ticketId);
        ticket.setAssignedStaffUuid(staffUuid);
        ticket.setUpdatedAt(Instant.now());
        tickets.save(ticket);

        auditLog.save(AuditLog.builder()
                .playerUuid(ticket.getPlayerUuid())
                .action("TICKET_ASSIGNED")
                .detail("#" + ticket.getId())
                .createdAt(Instant.now())
                .build());

        return toResponse(ticket, nickCache());
    }

    @Transactional
    public TicketResponse close(Long ticketId, String staffUuid) {
        Ticket ticket = requireTicket(ticketId);
        Instant now = Instant.now();
        ticket.setStatus(STATUS_CLOSED);
        ticket.setClosedAt(now);
        ticket.setUpdatedAt(now);
        tickets.save(ticket);

        auditLog.save(AuditLog.builder()
                .playerUuid(ticket.getPlayerUuid())
                .action("TICKET_CLOSED")
                .detail("#" + ticket.getId())
                .createdAt(now)
                .build());

        return toResponse(ticket, nickCache());
    }

    @Transactional
    public TicketResponse rate(Long ticketId, String playerUuid, int rating, String comment) {
        Ticket ticket = requireTicket(ticketId);
        if (!ticket.getPlayerUuid().equals(playerUuid)) {
            throw ApiException.forbidden("Hodnotit můžeš jen svůj vlastní ticket.");
        }
        if (!STATUS_CLOSED.equals(ticket.getStatus())) {
            throw ApiException.badRequest("Hodnotit lze jen uzavřený ticket.");
        }
        if (ticket.getRating() != null) {
            throw ApiException.conflict("Ticket už byl ohodnocen.");
        }
        if (rating < 1 || rating > 5) {
            throw ApiException.badRequest("Hodnocení musí být v rozsahu 1-5.");
        }

        ticket.setRating(rating);
        ticket.setRatingComment(comment);
        tickets.save(ticket);

        auditLog.save(AuditLog.builder()
                .playerUuid(playerUuid)
                .action("TICKET_RATED")
                .detail("#" + ticket.getId() + " - " + rating + "/5")
                .createdAt(Instant.now())
                .build());

        return toResponse(ticket, nickCache());
    }

    private void requireAccess(Ticket ticket, String callerUuid, boolean callerIsStaff) {
        if (!callerIsStaff && !ticket.getPlayerUuid().equals(callerUuid)) {
            throw ApiException.forbidden("Nemáš přístup k tomuto ticketu.");
        }
    }

    private Ticket requireTicket(Long id) {
        return tickets.findById(id).orElseThrow(() -> ApiException.notFound("Ticket nenalezen."));
    }

    private Map<String, String> nickCache() {
        return new HashMap<>();
    }

    private String nickFor(String uuid, Map<String, String> cache) {
        if (uuid == null) {
            return null;
        }
        return cache.computeIfAbsent(uuid, u -> players.findById(u).map(Player::getNick).orElse(null));
    }

    private TicketResponse toResponse(Ticket t, Map<String, String> cache) {
        return TicketResponse.builder()
                .id(t.getId())
                .playerUuid(t.getPlayerUuid())
                .playerNick(nickFor(t.getPlayerUuid(), cache))
                .subject(t.getSubject())
                .category(t.getCategory())
                .status(t.getStatus())
                .assignedStaffUuid(t.getAssignedStaffUuid())
                .assignedStaffNick(nickFor(t.getAssignedStaffUuid(), cache))
                .rating(t.getRating())
                .ratingComment(t.getRatingComment())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .closedAt(t.getClosedAt())
                .build();
    }

    private TicketMessageResponse toMessageResponse(TicketMessage m, Map<String, String> cache) {
        return TicketMessageResponse.builder()
                .id(m.getId())
                .authorUuid(m.getAuthorUuid())
                .authorNick(nickFor(m.getAuthorUuid(), cache))
                .staff(m.isStaff())
                .message(m.getMessage())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
