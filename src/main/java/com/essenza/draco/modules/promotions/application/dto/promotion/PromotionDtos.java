package com.essenza.draco.modules.promotions.application.dto.promotion;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/** Entrada y salida del panel de promociones automáticas de la tienda. */
public final class PromotionDtos {

    private PromotionDtos() {
    }

    /**
     * Promoción del panel. Según {@code type}: TIMED_PRICE (discountType PERCENT/AMOUNT, discountValue, endsAt
     * obligatoria), BUY_X_PAY_Y (buyQuantity, payQuantity), QUANTITY_DISCOUNT (discountType, discountValue, minQuantity)
     * o PACK (packPrice y packItems). Los tipos que no son pack aplican a productIds y/o categoryIds. {@code combinable}:
     * se suma con un cupón (si no, el comprador recibe lo que más le convenga).
     */
    @Schema(name = "PromotionInput")
    public record PromotionInput(String name, String description, String type, String discountType, BigDecimal discountValue,
                                 Integer buyQuantity, Integer payQuantity, Integer minQuantity, BigDecimal packPrice, Boolean combinable,
                                 Boolean active, LocalDateTime startsAt, LocalDateTime endsAt, List<Long> productIds,
                                 List<Long> categoryIds, List<PackItemInput> packItems) {
    }

    /** Producto del pack y sus unidades. */
    public record PackItemInput(Long productId, Integer quantity) {
    }

    /** {@code status}: INACTIVE, SCHEDULED, RUNNING o ENDED (hora de Colombia). */
    public record PromotionDto(Long id, String name, String description, String type, String discountType, BigDecimal discountValue,
                               Integer buyQuantity, Integer payQuantity, Integer minQuantity, BigDecimal packPrice, boolean combinable,
                               boolean active, LocalDateTime startsAt, LocalDateTime endsAt, List<Long> productIds,
                               List<Long> categoryIds, List<PackItemInput> packItems, String status) {
    }
}
