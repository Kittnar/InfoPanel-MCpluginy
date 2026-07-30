package cz.qplay.api.admin;

import jakarta.validation.constraints.NotBlank;

/**
 * Vstup formuláře "Odměny" - {@code coinsDelta}/{@code cratesDelta}/{@code vipDays} jsou
 * volitelné delty (mohou být i záporné), {@code vipForever} má přednost před {@code vipDays}.
 */
public record GrantRequest(
        @NotBlank String playerNick,
        Long coinsDelta,
        Integer cratesDelta,
        Integer vipDays,
        boolean vipForever
) {
}
