package cz.qplay.api.excuse;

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

/**
 * Omluvenky vyplňuje jen staff, proto je celý kontroler omezený na
 * MODERATOR+; schvalovací fronta (GET /all, POST /{id}/acknowledge) je
 * navíc omezená na ADMIN - metoda-level anotace přebíjí tu na třídě.
 */
@PreAuthorize("hasAuthority('MODERATOR')")
@RestController
@RequestMapping("/api/excuses")
public class ExcuseController {

    private final ExcuseService excuseService;

    public ExcuseController(ExcuseService excuseService) {
        this.excuseService = excuseService;
    }

    @PostMapping
    public StaffExcuseResponse create(@AuthenticationPrincipal String uuid,
                                       @Valid @RequestBody CreateExcuseRequest request) {
        return excuseService.create(uuid, request.dateFrom(), request.dateTo(), request.reason());
    }

    @GetMapping("/mine")
    public List<StaffExcuseResponse> mine(@AuthenticationPrincipal String uuid) {
        return excuseService.mine(uuid);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/all")
    public List<StaffExcuseResponse> all() {
        return excuseService.listAll();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/{id}/acknowledge")
    public StaffExcuseResponse acknowledge(@AuthenticationPrincipal String uuid, @PathVariable Long id) {
        return excuseService.acknowledge(id, uuid);
    }
}
