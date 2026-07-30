package cz.qplay.api.voucher;

import cz.qplay.api.dto.PlayerProfileResponse;
import lombok.Builder;

@Builder
public record RedeemResponse(
        PlayerProfileResponse profile,
        long coinsAmount,
        int cratesAmount
) {
}
