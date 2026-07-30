package cz.qplay.api.voucher;

import jakarta.validation.constraints.NotBlank;

public record RedeemVoucherRequest(@NotBlank String code) {
}
