package cz.qplay.api.shop;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Obrazovka "Obchod" - katalog položek a jejich nákup za coiny. */
@RestController
@RequestMapping("/api/shop")
public class ShopController {

    private final ShopService shopService;

    public ShopController(ShopService shopService) {
        this.shopService = shopService;
    }

    @GetMapping("/items")
    public List<ShopItemResponse> items() {
        return shopService.listActive();
    }

    @PostMapping("/purchase")
    public PurchaseResponse purchase(@AuthenticationPrincipal String uuid,
                                      @Valid @RequestBody PurchaseRequest request) {
        return shopService.purchase(uuid, request.itemId());
    }
}
