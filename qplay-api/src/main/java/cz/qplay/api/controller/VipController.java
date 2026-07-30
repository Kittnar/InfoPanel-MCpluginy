package cz.qplay.api.controller;

import cz.qplay.api.dto.ActivateVipCodeRequest;
import cz.qplay.api.dto.PlayerProfileResponse;
import cz.qplay.api.service.VipService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vip")
public class VipController {

    private final VipService vipService;

    public VipController(VipService vipService) {
        this.vipService = vipService;
    }

    @PostMapping("/activate")
    public PlayerProfileResponse activate(@AuthenticationPrincipal String uuid,
                                           @Valid @RequestBody ActivateVipCodeRequest request) {
        return vipService.activate(uuid, request.code());
    }
}
