package com.essenza.draco.modules.promotions.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * Cupón de canje de puntos: valor fijo de un solo uso, privado, con compra mínima del doble de su valor (así el descuento
 * nunca pasa del 50 % del pedido). Su código empieza por {@link #PREFIX}: el canal de lealtad solo toca esos cupones.
 */
public record LoyaltyVoucher(String code, BigDecimal amount, BigDecimal minimumOrder, LocalDateTime validFrom,
                             LocalDateTime validUntil) {

    public static final String PREFIX = "PTS-";
    public static final BigDecimal MIN_AMOUNT = new BigDecimal("1000");
    public static final BigDecimal MAX_AMOUNT = new BigDecimal("999999");
    public static final int MAX_DAYS = 90;
    static final Pattern CODE = Pattern.compile("^PTS-[A-Z0-9]{10}$");

    public static LoyaltyVoucher of(String code, BigDecimal amount, LocalDateTime now, int validDays) {
        if (code == null || !CODE.matcher(code).matches()) {
            throw new IllegalArgumentException("Código de canje no válido.");
        }
        if (amount == null || amount.stripTrailingZeros().scale() > 0 || amount.compareTo(MIN_AMOUNT) < 0
                || amount.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException("El canje debe ser un valor entero entre " + MIN_AMOUNT + " y " + MAX_AMOUNT + ".");
        }
        if (validDays < 1 || validDays > MAX_DAYS) {
            throw new IllegalArgumentException("La vigencia debe ser de 1 a " + MAX_DAYS + " días.");
        }
        // Un margen hacia atrás: el reloj de quien lo usa puede ir unos minutos detrás.
        return new LoyaltyVoucher(code, amount, amount.multiply(BigDecimal.TWO), now.minusMinutes(5), now.plusDays(validDays));
    }

    public static boolean isVoucherCode(String code) {
        return code != null && CODE.matcher(code).matches();
    }
}
