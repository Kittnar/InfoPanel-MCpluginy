package cz.qplay.api.vip;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;

/** Vstup formuláře "VIP Kód generátor" - vygeneruje {@code count} nových kódů se stejnými parametry. */
public record GenerateVipCodesRequest(
        @Min(1) @Max(100) int count,
        Integer durationDays,
        @PositiveOrZero long coinsBonus,
        @PositiveOrZero int cratesBonus
) {
}
