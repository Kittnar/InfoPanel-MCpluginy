package cz.qplay.api.voucher;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Obrazovka "Dárková poukázka" - dostupná každému přihlášenému hráči. */
@RestController
@RequestMapping("/api/vouchers")
public class VoucherController {

    private final VoucherService voucherService;

    public VoucherController(VoucherService voucherService) {
        this.voucherService = voucherService;
    }

    @PostMapping
    public VoucherResponse create(@AuthenticationPrincipal String uuid,
                                   @Valid @RequestBody CreateVoucherRequest request) {
        return voucherService.create(uuid, request);
    }

    @GetMapping("/mine")
    public List<VoucherResponse> mine(@AuthenticationPrincipal String uuid) {
        return voucherService.myVouchers(uuid);
    }

    @PostMapping("/redeem")
    public RedeemResponse redeem(@AuthenticationPrincipal String uuid,
                                  @Valid @RequestBody RedeemVoucherRequest request) {
        return voucherService.redeem(uuid, request.code());
    }
}
