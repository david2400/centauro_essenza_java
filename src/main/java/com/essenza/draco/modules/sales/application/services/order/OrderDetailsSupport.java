package com.essenza.draco.modules.sales.application.services.order;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.order.SaveOrderDetailsDto;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.LineState;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderDetails;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger.OrderHeader;
import com.essenza.draco.modules.sales.application.output.repository.OrderReferences;
import com.essenza.draco.modules.sales.application.services.customer.CustomerSync;
import com.essenza.draco.modules.sales.application.services.product_order.CreateProductOrderService;
import com.essenza.draco.modules.sales.domain.model.order.CustomerInfo;
import com.essenza.draco.modules.sales.domain.model.order.DeliveryInfo;
import com.essenza.draco.modules.sales.domain.model.order.DiscountType;
import com.essenza.draco.modules.sales.domain.model.order.OrderChannel;
import com.essenza.draco.modules.sales.domain.model.order.OrderEventType;
import com.essenza.draco.modules.sales.domain.model.order.OrderPriority;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.shared.common.inventory.StockReservations;
import com.essenza.draco.shared.common.promotions.Coupons.CouponTerms;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;

/**
 * Lógica compartida del alta completa y la edición de la cabecera de la orden: armado del detalle
 * con validaciones de referencias, descuento con bitácora y traslado de reservas al cambiar la
 * bodega. Reglas por estado: descuento, costo de envío y bodega solo en pendiente; método de
 * entrega y dirección hasta el despacho; cliente, origen y notas hasta entregar o cancelar.
 */
@Service
public class OrderDetailsSupport {

    final OrderLedger ledger;
    final OrderReferences references;
    final OrderSoporte soporte;
    final StockReservations reservations;
    final CreateProductOrderService lines;
    final Duration reservationTtl;
    final CustomerSync customerSync;

    public OrderDetailsSupport(OrderLedger ledger, OrderReferences references, OrderSoporte soporte,
                               StockReservations reservations, CreateProductOrderService lines,
                               @Value("${essenza.orders.reservation-ttl:PT24H}") Duration reservationTtl,
                               CustomerSync customerSync) {
        this.ledger = ledger;
        this.references = references;
        this.soporte = soporte;
        this.reservations = reservations;
        this.lines = lines;
        this.reservationTtl = reservationTtl;
        this.customerSync = customerSync;
    }

    /** Guarda el descuento si cambió (true) y deja constancia en la línea de tiempo. */
    boolean applyDiscount(Long orderId, OrderDetails current, SaveOrderDetailsDto.Discount input, boolean pending,
                          boolean audit) {
        DiscountType type = DiscountType.parse(input.type());
        BigDecimal value = null;
        Long couponId = null;
        String couponCode = null;
        String message;
        switch (type) {
            case NONE -> message = "NONE";
            case PERCENT, AMOUNT -> {
                value = input.value();
                if (value == null || value.signum() <= 0) {
                    throw new OrderRuleViolation("Indica el valor del descuento (mayor que 0).");
                }
                value = value.setScale(2, java.math.RoundingMode.HALF_UP);
                message = type.name() + ":" + value.toPlainString();
            }
            case COUPON -> {
                CouponTerms coupon = soporte.couponByCode(input.couponCode())
                        .orElseThrow(() -> new NotFoundException("No existe el cupón " + SoporteText.clean(input.couponCode(), 50) + "."));
                couponId = coupon.id();
                couponCode = coupon.code();
                message = "COUPON:" + coupon.code();
            }
            default -> throw new IllegalStateException();
        }
        boolean same = type == current.discountType() && Objects.equals(couponId, current.couponId())
                && (value == null ? current.discountValue() == null
                : current.discountValue() != null && value.compareTo(current.discountValue()) == 0);
        if (same) {
            return false;
        }
        if (!pending) {
            throw new ConflictException("El descuento solo se cambia mientras la orden está pendiente (cambia el total cobrado).");
        }
        ledger.saveDiscount(orderId, type, value, couponId, couponCode);
        if (audit) {
            soporte.log(orderId, OrderEventType.DISCOUNT, null, null, message, null);
        }
        return true;
    }

    void moveReservations(Long orderId, OrderHeader header, Long warehouseId) {
        Instant expires = (header.createdAt() != null ? header.createdAt() : Instant.now()).plus(reservationTtl);
        for (LineState line : ledger.lineStates(orderId)) {
            if (line.skuId() == null) {
                continue;
            }
            reservations.reserveLine(orderId, line.id(), line.productId(), line.skuId(), 0, expires);
            reservations.reserveLine(orderId, line.id(), line.productId(), line.skuId(), line.quantity(), expires, warehouseId);
        }
    }

    OrderDetails header(OrderDetails current, SaveOrderDetailsDto input, CustomerInfo customer, DeliveryInfo delivery,
                        OrderChannel channel) {
        Long storeId = input.storeId();
        if (storeId != null && !Objects.equals(storeId, current.storeId()) && references.store(storeId).isEmpty()) {
            throw new OrderRuleViolation("La tienda " + input.storeId() + " no existe o está inactiva.");
        }
        if (delivery.isPickup() && !Objects.equals(delivery.pickupStoreId(), current.delivery().pickupStoreId())
                && references.store(delivery.pickupStoreId()).isEmpty()) {
            throw new OrderRuleViolation("La tienda de retiro no existe o está inactiva.");
        }
        if (delivery.carrierId() != null && !Objects.equals(delivery.carrierId(), current.delivery().carrierId())
                && !references.carrierActive(delivery.carrierId())) {
            throw new OrderRuleViolation("La transportadora " + delivery.carrierId() + " no existe o está inactiva.");
        }
        Long warehouseId = input.warehouseId();
        if (warehouseId != null && !Objects.equals(warehouseId, current.warehouseId())
                && !references.warehouseActive(input.warehouseId())) {
            throw new OrderRuleViolation("La bodega " + input.warehouseId() + " no existe o está inactiva.");
        }
        return new OrderDetails(current.id(), current.state(), current.orderNumber(), channel.name(), current.cashSessionId(),
                input.complementaryOrder() != null ? SoporteText.clean(input.complementaryOrder(), 255) : current.complementaryOrder(),
                customer, delivery, storeId, warehouseId,
                input.assignedTo() != null ? SoporteText.clean(input.assignedTo(), 120) : current.assignedTo(),
                input.priority() != null ? OrderPriority.parse(input.priority()) : current.priority(),
                current.discountType(), current.discountValue(), current.couponId(), current.couponCode(),
                input.internalNotes() != null ? SoporteText.note(input.internalNotes(), 2000) : current.internalNotes(),
                input.customerNotes() != null ? SoporteText.note(input.customerNotes(), 2000) : current.customerNotes(),
                delivery.carrierId(), current.trackingNumber());
    }

    static CustomerInfo customerOf(SaveOrderDetailsDto.Customer c, CustomerInfo fallback) {
        if (c == null) {
            return fallback;
        }
        return CustomerInfo.of(c.customerId(), c.kind(), c.docType(), c.docNumber(), c.name(), c.email(), c.phone(),
                c.billingAddress(), c.billingCity());
    }

    static DeliveryInfo deliveryOf(SaveOrderDetailsDto.Delivery d, DeliveryInfo fallback) {
        if (d == null) {
            return fallback;
        }
        return DeliveryInfo.of(d.method(), d.pickupStoreId(), d.recipientName(), d.recipientPhone(), d.address(),
                d.addressDetail(), d.countryId(), d.stateId(), d.cityId(), d.country(), d.state(), d.city(), d.postalCode(),
                d.notes(), d.carrierId(), d.shippingAmount(), d.promisedDate());
    }
}
