package cz.qplay.api.ticket;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Obsluhuje jak hráčskou část podpory ({@code /api/tickets}, obrazovky
 * "Vytvořit ticket" a "Mé tickety"), tak staff frontu ({@code /api/admin/tickets},
 * obrazovka "Tickety - Admin"). Detail vlákna ({@code GET /api/tickets/{id}})
 * je společný pro obě strany - {@link TicketService#getThread} sám rozhoduje
 * o přístupu podle role volajícího.
 */
@RestController
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // --- hráčská část ---

    @PostMapping("/api/tickets")
    public TicketResponse create(@AuthenticationPrincipal String uuid,
                                  @Valid @RequestBody CreateTicketRequest request) {
        return ticketService.create(uuid, request.subject(), request.category(), request.message());
    }

    @GetMapping("/api/tickets")
    public List<TicketResponse> mine(@AuthenticationPrincipal String uuid) {
        return ticketService.listForPlayer(uuid);
    }

    @GetMapping("/api/tickets/{id}")
    public TicketThreadResponse thread(@AuthenticationPrincipal String uuid,
                                        @PathVariable Long id,
                                        Authentication authentication) {
        return ticketService.getThread(id, uuid, isStaff(authentication));
    }

    @PostMapping("/api/tickets/{id}/reply")
    public TicketResponse reply(@AuthenticationPrincipal String uuid,
                                 @PathVariable Long id,
                                 @Valid @RequestBody ReplyTicketRequest request) {
        return ticketService.reply(id, uuid, false, request.message());
    }

    @PostMapping("/api/tickets/{id}/rate")
    public TicketResponse rate(@AuthenticationPrincipal String uuid,
                                @PathVariable Long id,
                                @Valid @RequestBody RateTicketRequest request) {
        return ticketService.rate(id, uuid, request.rating(), request.comment());
    }

    // --- staff fronta ---

    @GetMapping("/api/admin/tickets")
    @PreAuthorize("hasAuthority('MODERATOR')")
    public List<TicketResponse> list(@RequestParam(required = false) String status) {
        return ticketService.listAll(status);
    }

    @PostMapping("/api/admin/tickets/{id}/assign")
    @PreAuthorize("hasAuthority('MODERATOR')")
    public TicketResponse assign(@AuthenticationPrincipal String staffUuid, @PathVariable Long id) {
        return ticketService.assign(id, staffUuid);
    }

    @PostMapping("/api/admin/tickets/{id}/close")
    @PreAuthorize("hasAuthority('MODERATOR')")
    public TicketResponse close(@AuthenticationPrincipal String staffUuid, @PathVariable Long id) {
        return ticketService.close(id, staffUuid);
    }

    @PostMapping("/api/admin/tickets/{id}/reply")
    @PreAuthorize("hasAuthority('MODERATOR')")
    public TicketResponse staffReply(@AuthenticationPrincipal String staffUuid,
                                      @PathVariable Long id,
                                      @Valid @RequestBody ReplyTicketRequest request) {
        return ticketService.reply(id, staffUuid, true, request.message());
    }

    private boolean isStaff(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("MODERATOR"));
    }
}
