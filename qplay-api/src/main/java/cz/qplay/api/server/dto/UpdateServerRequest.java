package cz.qplay.api.server.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Stejná pole jako {@link CreateServerRequest} - editační formulář posílá
 * vždy celý objekt. Výjimkou je {@code rconPassword}: prázdná hodnota
 * znamená "ponechat stávající heslo beze změny", protože se heslo nikdy
 * neposílá zpět do prohlížeče (viz {@link ServerResponse}).
 */
public record UpdateServerRequest(
        @NotBlank String name,
        String hostLabel,
        String ip,
        Integer port,
        Integer rconPort,
        String rconPassword,
        String logFilePath,
        String javaVersion,
        String agentVersion,
        Boolean autostart
) {
}
