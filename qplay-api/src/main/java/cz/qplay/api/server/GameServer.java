package cz.qplay.api.server;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Mapování na tabulku {@code servers} (viz db/schema.sql). Herní server
 * evidovaný v hostingovém panelu - připojovací údaje (ip, porty, RCON heslo,
 * cesta k logu) doplňuje admin ručně přes UI, dokud nejsou vyplněné, je
 * server jen "evidovaný" a ovládací akce nad ním nejsou dostupné.
 */
@Entity
@Table(name = "servers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GameServer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "server_uuid", length = 36, nullable = false)
    private String serverUuid;

    @Column(name = "name", length = 64, nullable = false)
    private String name;

    @Column(name = "host_label", length = 64)
    private String hostLabel;

    @Column(name = "ip", length = 64)
    private String ip;

    @Column(name = "port")
    private Integer port;

    @Column(name = "rcon_port")
    private Integer rconPort;

    @Column(name = "rcon_password", length = 255)
    private String rconPassword;

    @Column(name = "log_file_path", length = 255)
    private String logFilePath;

    @Column(name = "java_version", length = 64)
    private String javaVersion;

    @Column(name = "agent_version", length = 32)
    private String agentVersion;

    @Column(name = "autostart", nullable = false)
    private boolean autostart;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 24, nullable = false)
    private ServerStatus status;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /** RCON je použitelný, až je vyplněná ip, port i heslo. */
    public boolean rconConfigured() {
        return ip != null && !ip.isBlank() && rconPort != null && rconPassword != null && !rconPassword.isBlank();
    }
}
