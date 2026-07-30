package cz.qplay.api.voucher;

import lombok.Builder;

import java.time.Instant;

@Builder
public record VoucherResponse(
        String code,
        long coinsAmount,
        int cratesAmount,
        String message,
        Instant createdAt,
        String redeemedByNick,
        Instant redeemedAt
) {
}
