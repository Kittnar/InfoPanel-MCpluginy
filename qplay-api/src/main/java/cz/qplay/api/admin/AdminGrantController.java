package cz.qplay.api.admin;

import cz.qplay.api.dto.PlayerProfileResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/grants")
public class AdminGrantController {

    private final AdminGrantService adminGrantService;

    public AdminGrantController(AdminGrantService adminGrantService) {
        this.adminGrantService = adminGrantService;
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping
    public PlayerProfileResponse grant(@AuthenticationPrincipal String adminUuid,
                                        @Valid @RequestBody GrantRequest request) {
        return adminGrantService.grant(adminUuid, request);
    }
}
