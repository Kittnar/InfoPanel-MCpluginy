package cz.qplay.api.vip;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/vip-codes")
public class VipAdminController {

    private final VipCodeAdminService vipCodeAdminService;

    public VipAdminController(VipCodeAdminService vipCodeAdminService) {
        this.vipCodeAdminService = vipCodeAdminService;
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping
    public List<VipCodeResponse> generate(@AuthenticationPrincipal String adminUuid,
                                           @Valid @RequestBody GenerateVipCodesRequest request) {
        return vipCodeAdminService.generate(adminUuid, request);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping
    public List<VipCodeResponse> list(@RequestParam(required = false) Boolean used) {
        return vipCodeAdminService.list(used);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{code}")
    public Map<String, String> revoke(@AuthenticationPrincipal String adminUuid, @PathVariable String code) {
        vipCodeAdminService.revoke(adminUuid, code);
        return Map.of("status", "ok");
    }
}
