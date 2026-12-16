package com.essenza.draco.modules.promotions.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import com.essenza.draco.shared.common.promotions.Promotions;

/**
 * Promoción automática de la tienda (la crea el panel). {@code packItems}: producto → unidades (solo PACK);
 * {@code productIds}/{@code categoryIds}: a qué aplica (los demás tipos). {@code combinable}: se suma con un cupón.
 */
public record Promotion(Long id, String name, String description, String type, String discountType, BigDecimal discountValue,
                        Integer buyQuantity, Integer payQuantity, Integer minQuantity, BigDecimal packPrice, boolean combinable,
                        boolean active, LocalDateTime startsAt, LocalDateTime endsAt, List<Long> productIds, List<Long> categoryIds,
                        Map<Long, Integer> packItems) {

    /** Tope de productos y categorías por promoción. */
    public static final int MAX_TARGETS = 200;
    /** Tope de productos distintos en un pack. */
    public static final int MAX_PACK_ITEMS = 10;
    /** Tope de unidades de un producto en un pack. */
    public static final int MAX_PACK_UNITS = 99;

    public Promotion {
        productIds = productIds == null ? List.of() : List.copyOf(productIds);
        categoryIds = categoryIds == null ? List.of() : List.copyOf(categoryIds);
        packItems = packItems == null ? Map.of() : java.util.Collections.unmodifiableMap(new LinkedHashMap<>(packItems));
    }

    /** Estado para el panel en {@code now}: INACTIVE, SCHEDULED, RUNNING o ENDED. */
    public String status(LocalDateTime now) {
        if (!active) {
            return "INACTIVE";
        }
        if (startsAt != null && now.isBefore(startsAt)) {
            return "SCHEDULED";
        }
        return endsAt != null && !now.isBefore(endsAt) ? "ENDED" : "RUNNING";
    }

    /**
     * Valida y deja solo los campos del tipo (los demás quedan vacíos). Lanza {@link IllegalArgumentException} (400) con
     * un mensaje para el panel.
     */
    public Promotion validated() {
        String cleanName = name == null ? "" : name.strip();
        if (cleanName.isEmpty() || cleanName.length() > 160) {
            throw new IllegalArgumentException("Escribe el nombre de la promoción (hasta 160 caracteres).");
        }
        String cleanDescription = description == null || description.isBlank() ? null : description.strip();
        if (cleanDescription != null && cleanDescription.length() > 500) {
            throw new IllegalArgumentException("La descripción admite hasta 500 caracteres.");
        }
        String kind = type == null ? "" : type.strip().toUpperCase(Locale.ROOT);
        if (!Promotions.TYPES.contains(kind)) {
            throw new IllegalArgumentException("Tipo de promoción no válido: usa " + String.join(", ", Promotions.TYPES) + ".");
        }
        if (startsAt == null) {
            throw new IllegalArgumentException("Indica desde cuándo rige la promoción.");
        }
        if (endsAt != null && !endsAt.isAfter(startsAt)) {
            throw new IllegalArgumentException("La fecha de fin debe ser posterior a la de inicio.");
        }
        if (Promotions.TIMED_PRICE.equals(kind) && endsAt == null) {
            throw new IllegalArgumentException("Una oferta con tiempo necesita fecha de fin.");
        }

        String cleanDiscountType = null;
        BigDecimal cleanDiscount = null;
        Integer buy = null;
        Integer pay = null;
        Integer min = null;
        BigDecimal price = null;
        List<Long> products = List.of();
        List<Long> categories = List.of();
        Map<Long, Integer> pack = Map.of();
        switch (kind) {
            case Promotions.TIMED_PRICE, Promotions.QUANTITY_DISCOUNT -> {
                cleanDiscountType = discountType == null ? "" : discountType.strip().toUpperCase(Locale.ROOT);
                if (!"PERCENT".equals(cleanDiscountType) && !"AMOUNT".equals(cleanDiscountType)) {
                    throw new IllegalArgumentException("El descuento es en porcentaje (PERCENT) o en valor por unidad (AMOUNT).");
                }
                if (discountValue == null || discountValue.signum() <= 0) {
                    throw new IllegalArgumentException("Indica el descuento (mayor que 0).");
                }
                if ("PERCENT".equals(cleanDiscountType) && discountValue.compareTo(BigDecimal.valueOf(100)) > 0) {
                    throw new IllegalArgumentException("El porcentaje de descuento va de 0,01 a 100.");
                }
                cleanDiscount = discountValue;
                if (Promotions.QUANTITY_DISCOUNT.equals(kind)) {
                    if (minQuantity == null || minQuantity < 2 || minQuantity > 999) {
                        throw new IllegalArgumentException("El descuento por cantidad empieza desde 2 unidades (máximo 999).");
                    }
                    min = minQuantity;
                }
                products = ids(productIds);
                categories = ids(categoryIds);
            }
            case Promotions.BUY_X_PAY_Y -> {
                if (buyQuantity == null || payQuantity == null || buyQuantity < 2 || buyQuantity > 99 || payQuantity < 1
                        || payQuantity >= buyQuantity) {
                    throw new IllegalArgumentException("En \"lleva X paga Y\", X va de 2 a 99 y Y es al menos 1 y menor que X.");
                }
                buy = buyQuantity;
                pay = payQuantity;
                products = ids(productIds);
                categories = ids(categoryIds);
            }
            case Promotions.PACK -> {
                if (packPrice == null || packPrice.signum() <= 0) {
                    throw new IllegalArgumentException("Indica el precio del pack (mayor que 0).");
                }
                price = packPrice;
                Map<Long, Integer> clean = new LinkedHashMap<>();
                packItems.forEach((product, units) -> {
                    if (product == null || product <= 0 || units == null || units < 1 || units > MAX_PACK_UNITS) {
                        throw new IllegalArgumentException("Cada producto del pack lleva de 1 a " + MAX_PACK_UNITS + " unidades.");
                    }
                    clean.merge(product, units, Integer::sum);
                });
                int totalUnits = clean.values().stream().mapToInt(Integer::intValue).sum();
                if (clean.isEmpty() || totalUnits < 2) {
                    throw new IllegalArgumentException("Un pack lleva al menos dos unidades.");
                }
                if (clean.size() > MAX_PACK_ITEMS) {
                    throw new IllegalArgumentException("Un pack lleva hasta " + MAX_PACK_ITEMS + " productos distintos.");
                }
                pack = clean;
            }
            default -> throw new IllegalStateException(kind);
        }
        if (!Promotions.PACK.equals(kind) && products.isEmpty() && categories.isEmpty()) {
            throw new IllegalArgumentException("Elige al menos un producto o una categoría.");
        }
        return new Promotion(id, cleanName, cleanDescription, kind, cleanDiscountType, cleanDiscount, buy, pay, min, price, combinable,
                active, startsAt, endsAt, products, categories, pack);
    }

    /** Ids válidos, sin repetir, con tope. */
    private static List<Long> ids(List<Long> values) {
        List<Long> clean = values.stream().filter(Objects::nonNull).filter(v -> v > 0).distinct().toList();
        if (clean.size() > MAX_TARGETS) {
            throw new IllegalArgumentException("Una promoción aplica a hasta " + MAX_TARGETS + " productos y " + MAX_TARGETS
                    + " categorías.");
        }
        return clean;
    }
}
