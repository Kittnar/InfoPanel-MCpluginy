package cz.qplay.api.ban;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Cíl banu se zadává buď nickem, nebo UUID - alespoň jedno musí být vyplněné
 * (ověřuje se v {@link BanService}). {@code durationHours} je {@code null}
 * pro permanentní záznam.
 */
public record CreateBanRequest(
        String playerNick,
        String playerUuid,
        @NotBlank @Pattern(regexp = "^(BAN|MUTE)$", message = "Typ musí být BAN nebo MUTE")
        String type,
        @NotBlank
        String reason,
        Long durationHours
) {
}
