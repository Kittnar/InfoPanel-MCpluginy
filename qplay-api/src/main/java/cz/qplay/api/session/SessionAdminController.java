package cz.qplay.api.session;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/sessions")
public class SessionAdminController {

    private final SessionAdminService sessionAdminService;

    public SessionAdminController(SessionAdminService sessionAdminService) {
        this.sessionAdminService = sessionAdminService;
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping
    public List<SessionResponse> list() {
        return sessionAdminService.listAll();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/{id}/revoke")
    public Map<String, String> revoke(@AuthenticationPrincipal String adminUuid, @PathVariable Long id) {
        sessionAdminService.revoke(adminUuid, id);
        return Map.of("status", "ok");
    }
}
