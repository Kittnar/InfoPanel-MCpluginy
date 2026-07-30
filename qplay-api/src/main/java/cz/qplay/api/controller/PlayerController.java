package cz.qplay.api.controller;

import cz.qplay.api.dto.ChangeNickRequest;
import cz.qplay.api.dto.ChangePasswordRequest;
import cz.qplay.api.dto.PlayerProfileResponse;
import cz.qplay.api.dto.UpdateTogglesRequest;
import cz.qplay.api.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/player")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping("/me")
    public PlayerProfileResponse me(@AuthenticationPrincipal String uuid) {
        return playerService.getProfile(uuid);
    }

    @PatchMapping("/me/toggles")
    public PlayerProfileResponse updateToggles(@AuthenticationPrincipal String uuid,
                                                @RequestBody UpdateTogglesRequest request) {
        return playerService.updateToggles(uuid, request);
    }

    @PostMapping("/me/change-password")
    public Map<String, String> changePassword(@AuthenticationPrincipal String uuid,
                                                @Valid @RequestBody ChangePasswordRequest request) {
        playerService.changePassword(uuid, request);
        return Map.of("status", "ok");
    }

    @PostMapping("/me/change-nick")
    public PlayerProfileResponse changeNick(@AuthenticationPrincipal String uuid,
                                             @Valid @RequestBody ChangeNickRequest request) {
        return playerService.changeNick(uuid, request);
    }
}
