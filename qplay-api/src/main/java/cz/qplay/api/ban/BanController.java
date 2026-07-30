package cz.qplay.api.ban;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Obrazovky "Blacklist" (plná historie) a "Unbany" (jen aktivní záznamy). */
@RestController
@RequestMapping("/api/admin/bans")
@PreAuthorize("hasAuthority('MODERATOR')")
public class BanController {

    private final BanService banService;

    public BanController(BanService banService) {
        this.banService = banService;
    }

    @GetMapping
    public List<BanResponse> list(@RequestParam(required = false) Boolean active,
                                   @RequestParam(required = false) String type) {
        return Boolean.TRUE.equals(active) ? banService.listActive(type) : banService.listAll();
    }

    @PostMapping
    public BanResponse create(@AuthenticationPrincipal String moderatorUuid,
                               @Valid @RequestBody CreateBanRequest request) {
        return banService.create(moderatorUuid, request);
    }

    @PostMapping("/{id}/revoke")
    public BanResponse revoke(@AuthenticationPrincipal String moderatorUuid,
                               @PathVariable Long id,
                               @Valid @RequestBody RevokeBanRequest request) {
        return banService.revoke(id, moderatorUuid, request.reason());
    }
}
