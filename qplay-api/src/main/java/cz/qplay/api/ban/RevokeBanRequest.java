package cz.qplay.api.ban;

import jakarta.validation.constraints.NotBlank;

public record RevokeBanRequest(@NotBlank String reason) {
}
