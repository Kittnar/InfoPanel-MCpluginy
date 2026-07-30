package cz.qplay.api.shop;

import jakarta.validation.constraints.NotNull;

public record PurchaseRequest(
        @NotNull
        Long itemId
) {
}
