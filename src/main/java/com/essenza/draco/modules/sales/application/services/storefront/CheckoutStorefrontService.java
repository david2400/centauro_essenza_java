package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.SaveOrderDetailsDto;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.CreatePurchaseRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CheckoutRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.CheckoutResultDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ShippingOptionDto;
import com.essenza.draco.modules.sales.application.input.storefront.CheckoutStorefrontUseCase;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules.Address;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules.Buyer;
import com.essenza.draco.modules.sales.domain.model.storefront.StorefrontRules.CartLine;
import com.essenza.draco.shared.exceptions.ConflictException;

@Service
public class CheckoutStorefrontService implements CheckoutStorefrontUseCase {

    private final StorefrontSupport support;

    public CheckoutStorefrontService(StorefrontSupport support) {
        this.support = support;
    }

    /**
     * Crea la compra (un subpedido por vendedor, reserva stock u ofertas), el enlace de seguimiento y el link de pago,
     * todo en una transacción: si algo falla no queda nada a medias.
     */
    @Override
    @Transactional
    public CheckoutResultDto checkout(CheckoutRequest request, String clientKey) {
        long company = support.company();
        if (!support.checkoutLimiter.tryAcquire(clientKey, support.clock.instant())) {
            throw new ConflictException("Demasiados intentos de compra. Espera un momento e inténtalo de nuevo.");
        }
        if (request == null) {
            throw new OrderRuleViolation("Faltan los datos de la compra.");
        }
        if (!Boolean.TRUE.equals(request.acceptTerms())) {
            throw new OrderRuleViolation("Debes aceptar los términos y la política de datos.");
        }
        Buyer buyer = StorefrontSupport.buyer(request.buyer());
        Address address = StorefrontRules.address(request.delivery() == null ? null : new Address(request.delivery().recipientName(),
                request.delivery().phone(), request.delivery().address(), request.delivery().addressDetail(), request.delivery().city(),
                request.delivery().state(), request.delivery().notes()), buyer.name(), buyer.phone());
        List<CartLine> lines = StorefrontRules.cart(request.lines() == null ? null : request.lines().stream()
                .map(l -> l == null ? null : new CartLine(l.skuId(), l.offerId(), l.quantity() == null ? 0 : l.quantity())).toList());
        support.rejectServices(lines);
        Long method = support.gateway(request.paymentMethodId());
        var delivery = request.delivery();
        List<ShippingOptionDto> options = support.shippingOptions(company, delivery.countryId(), delivery.stateId(), delivery.cityId(),
                StorefrontSupport.label(address.city(), address.state()), lines);
        if (options.isEmpty()) {
            throw new OrderRuleViolation("Por ahora no hacemos envíos a " + address.city() + ".");
        }
        // Se vuelve a cotizar aquí: el valor del envío nunca sale del navegador, solo la opción elegida.
        ShippingOptionDto shippingOption = request.shippingOptionId() == null ? options.get(0) : options.stream()
                .filter(o -> o.id().equals(request.shippingOptionId())).findFirst()
                .orElseThrow(() -> new ConflictException("La opción de envío elegida ya no está disponible. Revisa el envío e inténtalo de nuevo."));
        Long carrierId = shippingOption.carrierId();

        // Promociones y cupón: se recalculan aquí (nada sale del navegador) y van como descuento de cada línea propia.
        StorefrontSupport.DiscountPlan discounts = support.plan(company, lines,
                request.couponCode() == null || request.couponCode().isBlank() ? null : request.couponCode().strip());
        SaveOrderDetailsDto details = StorefrontSupport.onlineOrder(StorefrontSupport.customer(buyer, address.address(), address.city()),
                new SaveOrderDetailsDto.Delivery("SHIPPING", null, address.recipientName(), address.phone(), address.address(),
                        address.addressDetail(), delivery.countryId(), delivery.stateId(), delivery.cityId(),
                        delivery.country() == null || delivery.country().isBlank() ? "Colombia" : delivery.country().trim(),
                        address.state(), address.city(), null, address.notes(), carrierId, shippingOption.amount(),
                        shippingOption.deliveryTo()),
                StorefrontSupport.couponOf(discounts.couponCode()), address.notes(), StorefrontSupport.promotionNote(discounts.promotions()));
        CreatePurchaseRequest create = new CreatePurchaseRequest(details,
                lines.stream().map(l -> new CreatePurchaseRequest.Line(l.skuId(), l.offerId(), l.quantity(),
                        l.offerId() == null ? StorefrontSupport.positive(discounts.promotions().discountOf(l.skuId())) : null)).toList());

        return support.open(company, buyer, create, method).result();
    }
}
