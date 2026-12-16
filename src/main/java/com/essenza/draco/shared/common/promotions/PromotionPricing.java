package com.essenza.draco.shared.common.promotions;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.essenza.draco.shared.common.promotions.Promotions.PromotionRule;

/**
 * Descuento de las promociones automáticas sobre las líneas de la tienda. Primero se arman los packs (el que más ahorra
 * primero, con las unidades de mayor precio); las unidades que quedan reciben, por línea, la promoción que más ahorra
 * (oferta con tiempo, lleva X paga Y o descuento por cantidad). Una unidad nunca recibe dos promociones. Sin efectos:
 * se usa igual para la vista previa del carrito y para la compra.
 */
public final class PromotionPricing {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal CENT = new BigDecimal("0.01");
    /** Tope de packs armados por compra (cantidades grandes no alargan el cálculo). */
    static final int MAX_PACKS = 500;

    private PromotionPricing() {
    }

    /** Línea de la tienda: {@code key} la identifica (p. ej. el SKU); {@code unitPrice}: precio de catálogo. */
    public record Item(long key, long productId, Long categoryId, BigDecimal unitPrice, int quantity) {
    }

    /** Promoción aplicada y cuánto descontó en total. */
    public record Applied(long promotionId, String name, String type, BigDecimal amount, boolean combinable) {
    }

    /** Descuento de cada línea (por {@code key}), promociones aplicadas y descuento total. */
    public record Result(Map<Long, BigDecimal> lineDiscounts, List<Applied> applied, BigDecimal total) {

        public BigDecimal discountOf(long key) {
            return lineDiscounts.getOrDefault(key, BigDecimal.ZERO.setScale(2));
        }

        /** ¿Todas las promociones aplicadas se pueden sumar con un cupón? */
        public boolean combinable() {
            return applied.stream().allMatch(Applied::combinable);
        }
    }

    /**
     * Aplica las promociones que rigen en {@code now}. {@code onlyCombinable}: solo las que se suman con un cupón (para
     * comparar con el cupón).
     */
    public static Result apply(List<Item> items, List<PromotionRule> rules, LocalDateTime now, boolean onlyCombinable) {
        Map<Long, BigDecimal> discounts = new LinkedHashMap<>();
        items.forEach(item -> discounts.put(item.key(), BigDecimal.ZERO));
        Map<Long, BigDecimal> byPromotion = new LinkedHashMap<>();
        Map<Long, PromotionRule> ruleOf = new LinkedHashMap<>();
        List<PromotionRule> running = rules == null ? List.of() : rules.stream()
                .filter(r -> r.type() != null && r.runningAt(now) && (!onlyCombinable || r.combinable()))
                .toList();
        int[] remaining = new int[items.size()];
        for (int i = 0; i < items.size(); i++) {
            remaining[i] = Math.max(0, items.get(i).quantity());
        }

        // 1. Packs: el que más ahorra primero, mientras alcancen las unidades.
        List<PromotionRule> packs = running.stream()
                .filter(r -> Promotions.PACK.equals(r.type()) && r.packPrice() != null && r.packPrice().signum() >= 0
                        && !r.packItems().isEmpty())
                .sorted(Comparator.comparing((PromotionRule r) -> packSaving(r, items)).reversed())
                .toList();
        int built = 0;
        for (PromotionRule pack : packs) {
            while (built < MAX_PACKS) {
                Map<Integer, Integer> take = takePack(pack, items, remaining);
                if (take == null) {
                    break;
                }
                List<Integer> indexes = new ArrayList<>(take.keySet());
                List<BigDecimal> amounts = new ArrayList<>();
                BigDecimal regular = BigDecimal.ZERO;
                for (int i : indexes) {
                    BigDecimal amount = items.get(i).unitPrice().multiply(BigDecimal.valueOf(take.get(i)));
                    amounts.add(amount);
                    regular = regular.add(amount);
                }
                BigDecimal saving = regular.subtract(pack.packPrice()).setScale(2, RoundingMode.HALF_UP);
                if (saving.signum() <= 0) {
                    break; // a estos precios el pack no ahorra nada
                }
                List<BigDecimal> shares = allocate(amounts, saving);
                for (int k = 0; k < indexes.size(); k++) {
                    int i = indexes.get(k);
                    remaining[i] -= take.get(i);
                    discounts.merge(items.get(i).key(), shares.get(k), BigDecimal::add);
                }
                byPromotion.merge(pack.id(), saving, BigDecimal::add);
                ruleOf.put(pack.id(), pack);
                built++;
            }
        }

        // 2. Unidades fuera de un pack: la promoción de la línea que más ahorra.
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            int units = remaining[i];
            if (units <= 0 || item.unitPrice() == null || item.unitPrice().signum() <= 0) {
                continue;
            }
            BigDecimal best = BigDecimal.ZERO;
            PromotionRule bestRule = null;
            for (PromotionRule rule : running) {
                if (Promotions.PACK.equals(rule.type()) || !rule.covers(item.productId(), item.categoryId())) {
                    continue;
                }
                BigDecimal discount = lineDiscount(rule, item.unitPrice(), units, item.quantity());
                if (discount.compareTo(best) > 0) {
                    best = discount;
                    bestRule = rule;
                }
            }
            if (bestRule != null) {
                best = best.min(item.unitPrice().multiply(BigDecimal.valueOf(units))).setScale(2, RoundingMode.HALF_UP);
                discounts.merge(item.key(), best, BigDecimal::add);
                byPromotion.merge(bestRule.id(), best, BigDecimal::add);
                ruleOf.put(bestRule.id(), bestRule);
            }
        }

        List<Applied> applied = new ArrayList<>();
        byPromotion.forEach((id, amount) -> {
            PromotionRule rule = ruleOf.get(id);
            applied.add(new Applied(id, rule.name(), rule.type(), amount.setScale(2, RoundingMode.HALF_UP), rule.combinable()));
        });
        discounts.replaceAll((key, value) -> value.setScale(2, RoundingMode.HALF_UP));
        BigDecimal total = discounts.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        return new Result(Collections.unmodifiableMap(discounts), List.copyOf(applied), total);
    }

    /** Descuento de una promoción de línea sobre {@code units} unidades ({@code lineQuantity}: unidades de la línea). */
    static BigDecimal lineDiscount(PromotionRule rule, BigDecimal price, int units, int lineQuantity) {
        return switch (rule.type()) {
            case Promotions.TIMED_PRICE -> perUnit(rule, price).multiply(BigDecimal.valueOf(units));
            case Promotions.QUANTITY_DISCOUNT -> rule.minQuantity() != null && lineQuantity >= rule.minQuantity()
                    ? perUnit(rule, price).multiply(BigDecimal.valueOf(units))
                    : BigDecimal.ZERO;
            case Promotions.BUY_X_PAY_Y -> {
                Integer buy = rule.buyQuantity();
                Integer pay = rule.payQuantity();
                if (buy == null || pay == null || buy <= 0 || pay < 0 || pay >= buy) {
                    yield BigDecimal.ZERO;
                }
                long free = (long) (units / buy) * (buy - pay);
                yield price.multiply(BigDecimal.valueOf(free));
            }
            default -> BigDecimal.ZERO;
        };
    }

    /** Descuento por unidad (porcentaje o valor), nunca mayor que el precio. */
    public static BigDecimal perUnit(PromotionRule rule, BigDecimal price) {
        if (price == null || rule.discountValue() == null || rule.discountValue().signum() <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        BigDecimal off = "PERCENT".equals(rule.discountType())
                ? price.multiply(rule.discountValue().min(HUNDRED)).divide(HUNDRED, 2, RoundingMode.HALF_UP)
                : rule.discountValue();
        return off.min(price).setScale(2, RoundingMode.HALF_UP);
    }

    /** Precio por unidad con la promoción (para mostrar una oferta con tiempo o por cantidad). */
    public static BigDecimal promoPrice(PromotionRule rule, BigDecimal price) {
        return price == null ? null : price.subtract(perUnit(rule, price)).setScale(2, RoundingMode.HALF_UP);
    }

    /** Ahorro de un pack a los precios más altos del carrito (−1 si falta un producto: se ordena al final). */
    static BigDecimal packSaving(PromotionRule pack, List<Item> items) {
        BigDecimal regular = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> entry : pack.packItems().entrySet()) {
            BigDecimal max = items.stream()
                    .filter(i -> i.productId() == entry.getKey() && i.unitPrice() != null)
                    .map(Item::unitPrice).max(Comparator.naturalOrder()).orElse(null);
            if (max == null || entry.getValue() == null || entry.getValue() <= 0) {
                return BigDecimal.ONE.negate();
            }
            regular = regular.add(max.multiply(BigDecimal.valueOf(entry.getValue())));
        }
        return regular.subtract(pack.packPrice());
    }

    /**
     * Unidades para armar un pack más: índice de la línea → unidades, tomando primero las de mayor precio. Null si no
     * alcanzan.
     */
    static Map<Integer, Integer> takePack(PromotionRule pack, List<Item> items, int[] remaining) {
        Map<Integer, Integer> take = new LinkedHashMap<>();
        for (Map.Entry<Long, Integer> entry : pack.packItems().entrySet()) {
            Integer units = entry.getValue();
            if (units == null || units <= 0) {
                return null;
            }
            List<Integer> candidates = new ArrayList<>();
            for (int i = 0; i < items.size(); i++) {
                Item item = items.get(i);
                if (item.productId() == entry.getKey() && remaining[i] > 0 && item.unitPrice() != null) {
                    candidates.add(i);
                }
            }
            candidates.sort((a, b) -> items.get(b).unitPrice().compareTo(items.get(a).unitPrice()));
            int missing = units;
            for (int i : candidates) {
                if (missing == 0) {
                    break;
                }
                int used = Math.min(missing, remaining[i]);
                take.merge(i, used, Integer::sum);
                missing -= used;
            }
            if (missing > 0) {
                return null;
            }
        }
        return take;
    }

    /** Reparte {@code target} en proporción a {@code amounts} (2 decimales); los centavos sobrantes van a las mayores. */
    static List<BigDecimal> allocate(List<BigDecimal> amounts, BigDecimal target) {
        BigDecimal total = amounts.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        List<BigDecimal> shares = new ArrayList<>();
        if (total.signum() <= 0) {
            amounts.forEach(a -> shares.add(BigDecimal.ZERO.setScale(2)));
            return shares;
        }
        BigDecimal goal = target.min(total).setScale(2, RoundingMode.HALF_UP);
        BigDecimal assigned = BigDecimal.ZERO;
        for (BigDecimal amount : amounts) {
            BigDecimal share = amount.multiply(goal).divide(total, 2, RoundingMode.DOWN);
            shares.add(share);
            assigned = assigned.add(share);
        }
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < amounts.size(); i++) {
            order.add(i);
        }
        order.sort((a, b) -> amounts.get(b).compareTo(amounts.get(a)));
        BigDecimal rest = goal.subtract(assigned);
        while (rest.signum() > 0) {
            boolean moved = false;
            for (int i : order) {
                if (rest.signum() <= 0) {
                    break;
                }
                if (shares.get(i).add(CENT).compareTo(amounts.get(i)) <= 0) {
                    shares.set(i, shares.get(i).add(CENT));
                    rest = rest.subtract(CENT);
                    moved = true;
                }
            }
            if (!moved) {
                break;
            }
        }
        return shares;
    }
}
