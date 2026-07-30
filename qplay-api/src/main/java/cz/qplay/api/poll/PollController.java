package cz.qplay.api.poll;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/polls")
public class PollController {

    private final PollService pollService;

    public PollController(PollService pollService) {
        this.pollService = pollService;
    }

    @GetMapping("/active")
    public PollResponse active(@AuthenticationPrincipal String uuid) {
        return pollService.activePoll(uuid);
    }

    @PostMapping("/{id}/vote")
    public Map<String, String> vote(@AuthenticationPrincipal String uuid,
                                     @PathVariable Long id,
                                     @Valid @RequestBody VoteRequest request) {
        pollService.vote(id, uuid, request.optionId());
        return Map.of("status", "ok");
    }

    @PreAuthorize("hasAuthority('MODERATOR')")
    @PostMapping
    public PollResponse create(@AuthenticationPrincipal String uuid, @Valid @RequestBody CreatePollRequest request) {
        return pollService.create(uuid, request);
    }

    @PreAuthorize("hasAuthority('MODERATOR')")
    @PostMapping("/{id}/close")
    public Map<String, String> close(@PathVariable Long id) {
        pollService.close(id);
        return Map.of("status", "ok");
    }
}
