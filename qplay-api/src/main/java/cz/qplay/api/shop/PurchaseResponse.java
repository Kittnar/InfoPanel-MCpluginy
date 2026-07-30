package cz.qplay.api.shop;

import cz.qplay.api.dto.PlayerProfileResponse;
import lombok.Builder;

@Builder
public record PurchaseResponse(
        PlayerProfileResponse profile,
        ShopItemResponse item
) {
}
