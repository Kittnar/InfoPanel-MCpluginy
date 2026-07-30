package cz.qplay.api.shop;

import lombok.Builder;

@Builder
public record ShopItemResponse(
        Long id,
        String name,
        String description,
        String type,
        int value,
        long priceCoins,
        boolean active
) {
}
