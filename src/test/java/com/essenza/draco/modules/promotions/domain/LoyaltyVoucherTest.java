package com.essenza.draco.modules.promotions.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.essenza.draco.modules.promotions.domain.model.LoyaltyVoucher;

class LoyaltyVoucherTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 28, 10, 0);

    @Test
    void discountNeverExceedsHalfTheOrder() {
        LoyaltyVoucher v = LoyaltyVoucher.of("PTS-ABCDEFGH23", new BigDecimal("5000"), NOW, 30);
        assertThat(v.minimumOrder()).isEqualByComparingTo("10000");
        assertThat(v.validUntil()).isEqualTo(NOW.plusDays(30));
        assertThat(v.validFrom()).isBefore(NOW);
    }

    @Test
    void rejectsOddAmountsCodesAndValidity() {
        assertThatThrownBy(() -> LoyaltyVoucher.of("PTS-ABCDEFGH23", new BigDecimal("999"), NOW, 30))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> LoyaltyVoucher.of("PTS-ABCDEFGH23", new BigDecimal("1500.50"), NOW, 30))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> LoyaltyVoucher.of("VERANO", new BigDecimal("5000"), NOW, 30))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> LoyaltyVoucher.of("PTS-ABCDEFGH23", new BigDecimal("5000"), NOW, 91))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(LoyaltyVoucher.isVoucherCode("PTS-ABCDEFGH23")).isTrue();
        assertThat(LoyaltyVoucher.isVoucherCode("BLACKFRIDAY")).isFalse();
    }
}
