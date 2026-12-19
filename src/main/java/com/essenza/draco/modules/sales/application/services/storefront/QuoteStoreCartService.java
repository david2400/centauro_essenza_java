package com.essenza.draco.modules.sales.application.services.storefront;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CartQuoteDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CouponRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.LineDiscountDto;
import com.essenza.draco.modules.sales.application.input.storefront.QuoteStoreCartUseCase;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules.CartLine;
import com.essenza.draco.shared.exceptions.ConflictException;

@Service
public class QuoteStoreCartService implements QuoteStoreCartUseCase {

    private final StorefrontSupport support;

    public QuoteStoreCartService(StorefrontSupport support) {
        this.support = support;
    }

    /**
     * Descuentos del carrito antes de pagar: promociones de la tienda y, si se escribió, el cupón (mismo cálculo que el
     * checkout). Con un código pasa además por el límite de cupones, para no adivinarlos.
     */
    @Override
    @Transactional(readOnly = true)
    public CartQuoteDto quote(CouponRequest request, String clientKey) {
        long company = support.company();
        if (!support.quoteLimiter.tryAcquire(clientKey, support.clock.instant())) {
            throw new ConflictException("Demasiadas consultas. Espera un momento e inténtalo de nuevo.");
        }
        if (request == null) {
            throw new OrderRuleViolation("Falta el carrito.");
        }
        String code = request.code() == null || request.code().isBlank() ? null : request.code().strip();
        if (code != null) {
            if (code.length() > 50) {
                throw new OrderRuleViolation("El código del cupón no es válido.");
            }
            if (!support.couponLimiter.tryAcquire(clientKey, support.clock.instant())) {
                throw new ConflictException("Demasiados intentos con cupones. Espera un momento e inténtalo de nuevo.");
            }
        }
        List<CartLine> lines = StorefrontRules.cart(request.lines() == null ? null : request.lines().stream()
                .map(l -> l == null ? null : new CartLine(l.skuId(), l.offerId(), l.quantity() == null ? 0 : l.quantity())).toList());
        StorefrontSupport.DiscountPlan plan = support.plan(company, lines, code);
        BigDecimal couponApplied = plan.coupon() != null && plan.coupon().valid() && !plan.couponReplaced()
                ? plan.coupon().discount() : BigDecimal.ZERO;
        return new CartQuoteDto(
                plan.promotions().lineDiscounts().entrySet().stream().filter(e -> e.getValue().signum() > 0)
                        .map(e -> new LineDiscountDto(e.getKey(), e.getValue())).toList(),
                plan.promotions().applied().stream().map(StorefrontSupport::appliedPromotion).toList(),
                plan.promotions().total(), plan.coupon(), plan.couponReplaced(), plan.promotions().total().add(couponApplied));
    }
}
