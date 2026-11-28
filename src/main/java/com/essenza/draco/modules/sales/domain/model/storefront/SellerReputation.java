package com.essenza.draco.modules.sales.domain.model.storefront;

/**
 * Reputación pública de un vendedor externo, calculada con sus subpedidos del último año (como el termómetro de un
 * marketplace). Solo mira lo que depende del vendedor:
 * <ul>
 *   <li>cancelaciones de pedidos ya pagados (si el comprador no pagó, no es culpa del vendedor);</li>
 *   <li>despachos a tiempo: enviado a más tardar el día límite de despacho ({@code ship_by});</li>
 *   <li>reclamos que se resolvieron a favor del comprador.</li>
 * </ul>
 * Con menos de {@link #MIN_SALES} ventas entregadas no hay nivel: se muestra como vendedor nuevo.
 *
 * @param level      1 (malo) a 5 (destacado); {@code null} para un vendedor nuevo
 * @param sales      ventas entregadas, redondeadas hacia abajo para mostrar ("+50 ventas")
 * @param onTime     porcentaje de despachos a tiempo; {@code null} si aún no hay despachos con fecha límite
 * @param cancelled  porcentaje de pedidos pagados que el vendedor canceló
 * @param claims     porcentaje de pedidos con reclamo resuelto a favor del comprador
 */
public record SellerReputation(Integer level, long sales, Integer onTime, int cancelled, int claims) {

    public static final int MIN_SALES = 5;
    /** Ventas entregadas para llegar al nivel 5 (además de cumplir los mejores umbrales). */
    public static final int TOP_SALES = 50;
    private static final long[] SALES_STEPS = {10, 25, 50, 100, 250, 500, 1_000, 5_000, 10_000, 50_000};

    /**
     * @param delivered       subpedidos entregados
     * @param cancelledPaid   subpedidos pagados y luego cancelados
     * @param withDeadline    despachados que tenían fecha límite de despacho
     * @param shippedOnTime   de esos, los despachados a más tardar ese día
     * @param claimsLost      reclamos resueltos a favor del comprador
     */
    public static SellerReputation of(long delivered, long cancelledPaid, long withDeadline, long shippedOnTime, long claimsLost) {
        long d = Math.max(0, delivered);
        long c = Math.max(0, cancelledPaid);
        long closed = d + c;
        double cancelRate = closed == 0 ? 0 : (double) c / closed;
        double claimRate = closed == 0 ? 0 : Math.min(1, (double) Math.max(0, claimsLost) / closed);
        Double onTimeRate = withDeadline <= 0 ? null : (double) Math.max(0, Math.min(shippedOnTime, withDeadline)) / withDeadline;
        Integer level = d < MIN_SALES ? null : level(d, cancelRate, claimRate, onTimeRate);
        return new SellerReputation(level, shownSales(d), onTimeRate == null ? null : percent(onTimeRate), percent(cancelRate),
                percent(claimRate));
    }

    private static int level(long delivered, double cancelRate, double claimRate, Double onTimeRate) {
        double onTime = onTimeRate == null ? 1 : onTimeRate;
        if (cancelRate > 0.10 || claimRate > 0.06 || onTime < 0.70) {
            return 1;
        }
        if (cancelRate > 0.06 || claimRate > 0.04 || onTime < 0.80) {
            return 2;
        }
        if (cancelRate > 0.03 || claimRate > 0.02 || onTime < 0.90) {
            return 3;
        }
        return delivered >= TOP_SALES ? 5 : 4;
    }

    /** Ventas para mostrar: exactas hasta 9 y luego el escalón alcanzado (no se publica el número exacto). */
    static long shownSales(long delivered) {
        long shown = delivered < SALES_STEPS[0] ? delivered : 0;
        for (long step : SALES_STEPS) {
            if (delivered >= step) {
                shown = step;
            }
        }
        return shown;
    }

    private static int percent(double rate) {
        return (int) Math.round(rate * 100);
    }
}
