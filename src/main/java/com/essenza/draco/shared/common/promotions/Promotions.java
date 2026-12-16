package com.essenza.draco.shared.common.promotions;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Contrato de Promociones para que Ventas muestre y aplique las promociones automáticas de la tienda: oferta con
 * tiempo, lleva X paga Y, pack y descuento por cantidad. Lo implementa Promociones. Igual que los cupones, solo aplican
 * a lo que vende la tienda (no a las ofertas de vendedores externos) y las crea solo la tienda.
 */
public interface Promotions {

    /** Precio rebajado entre dos fechas (por unidad, en porcentaje o valor). */
    String TIMED_PRICE = "TIMED_PRICE";
    /** Lleva {@code buyQuantity}, paga {@code payQuantity} (de la misma referencia). */
    String BUY_X_PAY_Y = "BUY_X_PAY_Y";
    /** Varios productos juntos a {@code packPrice}. */
    String PACK = "PACK";
    /** Descuento por unidad desde {@code minQuantity} unidades de la misma referencia. */
    String QUANTITY_DISCOUNT = "QUANTITY_DISCOUNT";

    List<String> TYPES = List.of(TIMED_PRICE, BUY_X_PAY_Y, PACK, QUANTITY_DISCOUNT);

    /**
     * Una promoción vigente. {@code discountType} (PERCENT o AMOUNT) y {@code discountValue}: descuento por unidad de
     * TIMED_PRICE y QUANTITY_DISCOUNT. {@code products} y {@code categories}: a qué aplica (no en PACK);
     * {@code packItems}: producto → unidades del pack. {@code combinable}: se suma con un cupón; si no, el comprador
     * recibe lo que más le convenga (la promoción o el cupón).
     */
    record PromotionRule(long id, String name, String type, String discountType, BigDecimal discountValue, Integer buyQuantity,
                         Integer payQuantity, Integer minQuantity, BigDecimal packPrice, boolean combinable, LocalDateTime startsAt,
                         LocalDateTime endsAt, Set<Long> products, Set<Long> categories, Map<Long, Integer> packItems) {

        public PromotionRule {
            products = products == null ? Set.of() : Set.copyOf(products);
            categories = categories == null ? Set.of() : Set.copyOf(categories);
            packItems = packItems == null ? Map.of() : Map.copyOf(packItems);
        }

        /** ¿Rige en {@code now}? (desde el inicio, inclusive, hasta el fin, exclusive). */
        public boolean runningAt(LocalDateTime now) {
            return (startsAt == null || !now.isBefore(startsAt)) && (endsAt == null || now.isBefore(endsAt));
        }

        /** ¿Aplica al producto? (por producto o por su categoría; un pack, si el producto es parte de él). */
        public boolean covers(long productId, Long categoryId) {
            if (PACK.equals(type)) {
                return packItems.containsKey(productId);
            }
            return products.contains(productId) || (categoryId != null && categories.contains(categoryId));
        }
    }

    /** Promociones activas de la empresa que rigen en {@code now}. */
    List<PromotionRule> active(long companyId, LocalDateTime now);
}
