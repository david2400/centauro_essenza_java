package com.essenza.draco.modules.sales.application.services.storefront;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CouponQuoteDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CouponRequest;
import com.essenza.draco.modules.sales.application.input.storefront.QuoteStoreCouponUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore.SkuRef;
import com.essenza.draco.modules.sales.domain.model.order.CouponRule;
import com.essenza.draco.modules.sales.domain.model.order.DiscountType;
import com.essenza.draco.modules.sales.domain.model.order.OrderPricing;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules.CartLine;
import com.essenza.draco.shared.common.promotions.Coupons.CouponTerms;
import com.essenza.draco.shared.exceptions.ConflictException;

@Service
public class QuoteStoreCouponService implements QuoteStoreCouponUseCase {

    private final StorefrontSupport support;

    public QuoteStoreCouponService(StorefrontSupport support) {
        this.support = support;
    }

    /**
     * Vista previa de un cupón para el carrito. Los cupones son de la tienda: aplican solo a lo que ella vende (su
     * subpedido), con las mismas reglas que una orden del panel (vigencia, usos, compra mínima, productos y
     * categorías). No reserva nada; el checkout lo vuelve a validar. Límite propio para no adivinar códigos.
     */
    @Override
    @Transactional(readOnly = true)
    public CouponQuoteDto coupon(CouponRequest request, String clientKey) {
        support.company();
        if (!support.couponLimiter.tryAcquire(clientKey, support.clock.instant())) {
            throw new ConflictException("Demasiados intentos con cupones. Espera un momento e inténtalo de nuevo.");
        }
        String code = request == null || request.code() == null ? "" : request.code().strip();
        if (code.isEmpty() || code.length() > 50) {
            throw new OrderRuleViolation("Escribe el código del cupón.");
        }
        List<CartLine> lines = StorefrontRules.cart(request.lines() == null ? null : request.lines().stream()
                .map(l -> l == null ? null : new CartLine(l.skuId(), l.offerId(), l.quantity() == null ? 0 : l.quantity())).toList());
        CouponTerms terms = support.coupons == null ? null : support.coupons.findByCode(code).orElse(null);
        if (terms == null) {
            return new CouponQuoteDto(false, code, BigDecimal.ZERO, false, "El cupón " + code + " no existe.");
        }
        List<CartLine> own = lines.stream().filter(l -> l.offerId() == null).toList();
        if (own.isEmpty()) {
            return new CouponQuoteDto(false, terms.code(), BigDecimal.ZERO, false,
                    "Los cupones aplican a los productos que vende la tienda; tu carrito no tiene ninguno.");
        }
        Map<Long, SkuRef> refs = support.read.skuRefs(own.stream().map(CartLine::skuId).distinct().toList());
        List<OrderPricing.PricedLine> priced = new ArrayList<>();
        long lineId = 0;
        for (CartLine line : own) {
            SkuRef ref = refs.get(line.skuId());
            if (ref == null || ref.price() == null) {
                continue; // ya no se vende: el checkout lo rechaza con su mensaje
            }
            priced.add(new OrderPricing.PricedLine(++lineId, ref.productId(), ref.categoryId(),
                    ref.price().multiply(BigDecimal.valueOf(line.quantity()))));
        }
        CouponRule rule = StorefrontSupport.couponRule(terms);
        try {
            OrderPricing.Result result = OrderPricing.price(priced, DiscountType.COUPON, null, rule, false, BigDecimal.ZERO,
                    LocalDateTime.now(support.clock.withZone(StorefrontSupport.ZONE)));
            return new CouponQuoteDto(true, terms.code(), result.discountAmount(), rule.freeShipping(), null);
        } catch (OrderRuleViolation e) {
            return new CouponQuoteDto(false, terms.code(), BigDecimal.ZERO, false, e.getMessage());
        }
    }
}
