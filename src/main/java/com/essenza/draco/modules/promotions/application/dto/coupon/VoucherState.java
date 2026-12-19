package com.essenza.draco.modules.promotions.application.dto.coupon;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Estado de un cupón de canje de puntos de lealtad. */
public record VoucherState(String code, BigDecimal amount, BigDecimal minimumOrder, LocalDateTime validUntil,
                           boolean active, boolean used) {
}
