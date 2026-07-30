package cz.qplay.api.changelog;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/changelog")
public class ChangelogController {

    private final ChangelogService changelogService;

    public ChangelogController(ChangelogService changelogService) {
        this.changelogService = changelogService;
    }

    @GetMapping
    public List<ChangelogEntryResponse> list() {
        return changelogService.list();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping
    public ChangelogEntryResponse publish(@AuthenticationPrincipal String uuid,
                                           @Valid @RequestBody PublishChangelogRequest request) {
        return changelogService.publish(uuid, request);
    }
}
