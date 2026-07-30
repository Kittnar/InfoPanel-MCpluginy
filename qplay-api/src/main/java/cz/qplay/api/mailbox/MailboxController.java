package cz.qplay.api.mailbox;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mailbox")
public class MailboxController {

    private final MailboxService mailboxService;

    public MailboxController(MailboxService mailboxService) {
        this.mailboxService = mailboxService;
    }

    @GetMapping("/inbox")
    public List<MailboxMessageResponse> inbox(@AuthenticationPrincipal String uuid) {
        return mailboxService.inbox(uuid);
    }

    @GetMapping("/unread-count")
    public UnreadCountResponse unreadCount(@AuthenticationPrincipal String uuid) {
        return new UnreadCountResponse(mailboxService.unreadCount(uuid));
    }

    @PostMapping("/{id}/read")
    public Map<String, String> markRead(@AuthenticationPrincipal String uuid, @PathVariable Long id) {
        mailboxService.markRead(id, uuid);
        return Map.of("status", "ok");
    }

    @PreAuthorize("hasAuthority('MODERATOR')")
    @PostMapping("/send")
    public Map<String, String> send(@AuthenticationPrincipal String uuid,
                                     @Valid @RequestBody SendMailboxMessageRequest request) {
        mailboxService.send(uuid, request.recipientNick(), request.subject(), request.body());
        return Map.of("status", "ok");
    }
}
