package cz.qplay.api.server;

import cz.qplay.api.server.dto.ConsoleCommandRequest;
import cz.qplay.api.server.dto.CreateServerRequest;
import cz.qplay.api.server.dto.ServerConsoleResponse;
import cz.qplay.api.server.dto.ServerResponse;
import cz.qplay.api.server.dto.UpdateServerRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/servers")
public class GameServerController {

    private final GameServerService serverService;

    public GameServerController(GameServerService serverService) {
        this.serverService = serverService;
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping
    public List<ServerResponse> list() {
        return serverService.list();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/{id}")
    public ServerResponse get(@PathVariable Long id) {
        return serverService.get(id);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping
    public ServerResponse create(@Valid @RequestBody CreateServerRequest request) {
        return serverService.create(request);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{id}")
    public ServerResponse update(@PathVariable Long id, @Valid @RequestBody UpdateServerRequest request) {
        return serverService.update(id, request);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        serverService.delete(id);
        return Map.of("status", "ok");
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/{id}/start")
    public ServerResponse start(@PathVariable Long id) {
        return serverService.start(id);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/{id}/graceful-shutdown")
    public ServerResponse gracefulShutdown(@PathVariable Long id) {
        return serverService.gracefulShutdown(id);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/{id}/suspend")
    public ServerResponse suspend(@PathVariable Long id) {
        return serverService.suspend(id);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/{id}/kill")
    public ServerResponse kill(@PathVariable Long id) {
        return serverService.kill(id);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/{id}/console")
    public ServerConsoleResponse console(@PathVariable Long id) {
        return serverService.consoleLines(id);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/{id}/console/command")
    public Map<String, String> sendCommand(@PathVariable Long id, @Valid @RequestBody ConsoleCommandRequest request) {
        return Map.of("response", serverService.sendCommand(id, request));
    }
}
