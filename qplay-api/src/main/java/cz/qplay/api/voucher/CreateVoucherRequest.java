package cz.qplay.api.voucher;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Aspoň jedna z částek musí být kladná - ověřuje se v {@link VoucherService},
 * protože záleží na kombinaci obou hodnot najednou.
 */
public record CreateVoucherRequest(
        @NotNull @Min(0) Long coinsAmount,
        @NotNull @Min(0) Integer cratesAmount,
        String message
) {
}
