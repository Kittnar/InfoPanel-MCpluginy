package cz.qplay.api.server.dto;

import jakarta.validation.constraints.NotBlank;

/** Všechna připojovací pole jsou volitelná - server lze založit jen se jménem a doplnit později. */
public record CreateServerRequest(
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
