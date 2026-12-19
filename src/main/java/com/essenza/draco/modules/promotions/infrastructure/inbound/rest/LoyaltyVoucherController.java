package com.essenza.draco.modules.promotions.infrastructure.inbound.rest;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.essenza.draco.modules.promotions.application.dto.coupon.VoucherState;
import com.essenza.draco.modules.promotions.application.input.loyalty_voucher.CancelLoyaltyVoucherUseCase;
import com.essenza.draco.modules.promotions.application.input.loyalty_voucher.FindLoyaltyVoucherUseCase;
import com.essenza.draco.modules.promotions.application.input.loyalty_voucher.IssueLoyaltyVoucherUseCase;

import io.swagger.v3.oas.annotations.Hidden;

/**
 * Canal de servicio a servicio para centauro_cliente (lealtad): vive bajo {@code /storefront} (ruta pública) pero
 * exige la llave compartida {@code X-Voucher-Key} ({@code essenza.loyalty.voucher-key}, solo por variable de entorno).
 * Sin llave configurada responde 404, como si no existiera.
 */
@Hidden
@RestController
@RequestMapping("/storefront/loyalty/vouchers")
public class LoyaltyVoucherController {

    static final String KEY_HEADER = "X-Voucher-Key";
    static final int MIN_KEY = 32;

    private final IssueLoyaltyVoucherUseCase issueVoucher;
    private final FindLoyaltyVoucherUseCase findVoucher;
    private final CancelLoyaltyVoucherUseCase cancelVoucher;
    private final byte[] key;

    public LoyaltyVoucherController(IssueLoyaltyVoucherUseCase issueVoucher, FindLoyaltyVoucherUseCase findVoucher,
                                    CancelLoyaltyVoucherUseCase cancelVoucher,
                                    @Value("${essenza.loyalty.voucher-key:}") String key) {
        this.issueVoucher = issueVoucher;
        this.findVoucher = findVoucher;
        this.cancelVoucher = cancelVoucher;
        this.key = key == null || key.length() < MIN_KEY ? new byte[0] : key.getBytes(StandardCharsets.UTF_8);
    }

    public record IssueRequest(BigDecimal amount, Integer validDays) {
    }

    public record CancelResult(boolean cancelled) {
    }

    @PostMapping
    public ResponseEntity<VoucherState> issue(@RequestHeader(value = KEY_HEADER, required = false) String presented,
                                              @RequestBody IssueRequest request) {
        if (!allowed(presented)) {
            return deny();
        }
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore())
                .body(issueVoucher.issue(request.amount(), request.validDays() == null ? 30 : request.validDays()));
    }

    @GetMapping("/{code}")
    public ResponseEntity<VoucherState> find(@RequestHeader(value = KEY_HEADER, required = false) String presented,
                                             @PathVariable String code) {
        if (!allowed(presented)) {
            return deny();
        }
        return findVoucher.find(code).map(v -> ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(v))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{code}/cancel")
    public ResponseEntity<CancelResult> cancel(@RequestHeader(value = KEY_HEADER, required = false) String presented,
                                               @PathVariable String code) {
        if (!allowed(presented)) {
            return deny();
        }
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(new CancelResult(cancelVoucher.cancel(code)));
    }

    private boolean allowed(String presented) {
        return key.length > 0 && presented != null
                && MessageDigest.isEqual(key, presented.getBytes(StandardCharsets.UTF_8));
    }

    private static <T> ResponseEntity<T> deny() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}
