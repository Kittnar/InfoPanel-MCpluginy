package cz.qplay.api.server;

import cz.qplay.api.exception.ApiException;
import cz.qplay.api.server.dto.ConsoleCommandRequest;
import cz.qplay.api.server.dto.CreateServerRequest;
import cz.qplay.api.server.dto.ServerConsoleResponse;
import cz.qplay.api.server.dto.ServerResponse;
import cz.qplay.api.server.dto.UpdateServerRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Správa serverů v admin sekci "Servery". Ovládací akce (start/shutdown/
 * suspend/kill) zapisují do DB požadovaný stav a tam, kde to jde přes RCON
 * (graceful shutdown), pošlou i skutečný příkaz - jinde je potřeba
 * hostingový agent mimo tuto aplikaci, viz komentáře u jednotlivých metod.
 */
@Service
public class GameServerService {

    private final GameServerJpaRepository servers;
    private final RconClient rconClient;
    private final LogTailService logTailService;

    public GameServerService(GameServerJpaRepository servers, RconClient rconClient, LogTailService logTailService) {
        this.servers = servers;
        this.rconClient = rconClient;
        this.logTailService = logTailService;
    }

    @Transactional(readOnly = true)
    public List<ServerResponse> list() {
        return servers.findAllByOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ServerResponse get(Long id) {
        return toResponse(require(id));
    }

    @Transactional
    public ServerResponse create(CreateServerRequest request) {
        Instant now = Instant.now();
        GameServer server = GameServer.builder()
                .serverUuid(UUID.randomUUID().toString())
                .name(requireName(request.name()))
                .hostLabel(blankToNull(request.hostLabel()))
                .ip(blankToNull(request.ip()))
                .port(request.port())
                .rconPort(request.rconPort())
                .rconPassword(blankToNull(request.rconPassword()))
                .logFilePath(blankToNull(request.logFilePath()))
                .javaVersion(blankToNull(request.javaVersion()))
                .agentVersion(blankToNull(request.agentVersion()))
                .autostart(Boolean.TRUE.equals(request.autostart()))
                .status(ServerStatus.UNKNOWN)
                .createdAt(now)
                .updatedAt(now)
                .build();
        return toResponse(servers.save(server));
    }

    @Transactional
    public ServerResponse update(Long id, UpdateServerRequest request) {
        GameServer server = require(id);
        server.setName(requireName(request.name()));
        server.setHostLabel(blankToNull(request.hostLabel()));
        server.setIp(blankToNull(request.ip()));
        server.setPort(request.port());
        server.setRconPort(request.rconPort());
        if (request.rconPassword() != null && !request.rconPassword().isBlank()) {
            server.setRconPassword(request.rconPassword().trim());
        }
        server.setLogFilePath(blankToNull(request.logFilePath()));
        server.setJavaVersion(blankToNull(request.javaVersion()));
        server.setAgentVersion(blankToNull(request.agentVersion()));
        server.setAutostart(Boolean.TRUE.equals(request.autostart()));
        server.setUpdatedAt(Instant.now());
        return toResponse(servers.save(server));
    }

    @Transactional
    public void delete(Long id) {
        servers.delete(require(id));
    }

    @Transactional(readOnly = true)
    public String sendCommand(Long id, ConsoleCommandRequest request) {
        GameServer server = require(id);
        requireRcon(server);
        return rconClient.sendCommand(server.getIp(), server.getRconPort(), server.getRconPassword(), request.command());
    }

    @Transactional(readOnly = true)
    public ServerConsoleResponse consoleLines(Long id) {
        GameServer server = require(id);
        if (server.getLogFilePath() == null || server.getLogFilePath().isBlank()) {
            throw ApiException.badRequest("Cesta k log souboru není pro tento server nastavena.");
        }
        return ServerConsoleResponse.builder()
                .lines(logTailService.tail(server.getLogFilePath()))
                .build();
    }

    /**
     * Spuštění samotného Java procesu zajišťuje hostingový agent/skript mimo
     * tuto aplikaci, sem se jen zapisuje požadovaný stav - agent si ho po
     * svém zapojení přečte a server podle něj reálně nastartuje.
     */
    @Transactional
    public ServerResponse start(Long id) {
        GameServer server = require(id);
        server.setStatus(ServerStatus.STARTING);
        server.setStartedAt(Instant.now());
        server.setUpdatedAt(Instant.now());
        return toResponse(servers.save(server));
    }

    @Transactional
    public ServerResponse gracefulShutdown(Long id) {
        GameServer server = require(id);
        if (server.rconConfigured()) {
            rconClient.sendCommand(server.getIp(), server.getRconPort(), server.getRconPassword(), "stop");
        }
        server.setStatus(ServerStatus.STOPPING);
        server.setUpdatedAt(Instant.now());
        return toResponse(servers.save(server));
    }

    /**
     * Suspend je akce na úrovni hostingového poskytovatele (pozastavení
     * instance/předplatného) - tato aplikace k tomu přístup nemá, jen si
     * eviduje výsledný stav.
     */
    @Transactional
    public ServerResponse suspend(Long id) {
        GameServer server = require(id);
        server.setStatus(ServerStatus.SUSPENDED);
        server.setUpdatedAt(Instant.now());
        return toResponse(servers.save(server));
    }

    /**
     * Tvrdé ukončení procesu vyžaduje přístup na úrovni hostu (OS signál),
     * který tato aplikace sama o sobě nemá - stejně jako u start() se tu jen
     * zapisuje požadovaný stav pro budoucího hostingového agenta.
     */
    @Transactional
    public ServerResponse kill(Long id) {
        GameServer server = require(id);
        server.setStatus(ServerStatus.OFFLINE);
        server.setUpdatedAt(Instant.now());
        return toResponse(servers.save(server));
    }

    private void requireRcon(GameServer server) {
        if (!server.rconConfigured()) {
            throw ApiException.badRequest("RCON není pro tento server nastaven.");
        }
    }

    private GameServer require(Long id) {
        return servers.findById(id).orElseThrow(() -> ApiException.notFound("Server nenalezen."));
    }

    private String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw ApiException.badRequest("Název serveru je povinný.");
        }
        return name.trim();
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private ServerResponse toResponse(GameServer server) {
        boolean reachable = server.rconConfigured()
                && rconClient.ping(server.getIp(), server.getRconPort(), server.getRconPassword());

        Long uptimeSeconds = null;
        if (server.getStatus() == ServerStatus.ONLINE && server.getStartedAt() != null) {
            uptimeSeconds = Duration.between(server.getStartedAt(), Instant.now()).getSeconds();
        }

        return ServerResponse.builder()
                .id(server.getId())
                .serverUuid(server.getServerUuid())
                .name(server.getName())
                .hostLabel(server.getHostLabel())
                .ip(server.getIp())
                .port(server.getPort())
                .rconPort(server.getRconPort())
                .rconConfigured(server.rconConfigured())
                .logFilePath(server.getLogFilePath())
                .javaVersion(server.getJavaVersion())
                .agentVersion(server.getAgentVersion())
                .autostart(server.isAutostart())
                .status(server.getStatus().name())
                .startedAt(server.getStartedAt())
                .uptimeSeconds(uptimeSeconds)
                .reachable(reachable)
                .createdAt(server.getCreatedAt())
                .updatedAt(server.getUpdatedAt())
                .build();
    }
}
