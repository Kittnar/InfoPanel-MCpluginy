package cz.qplay.api.server.dto;

import jakarta.validation.constraints.NotBlank;

public record ConsoleCommandRequest(@NotBlank String command) {
}
