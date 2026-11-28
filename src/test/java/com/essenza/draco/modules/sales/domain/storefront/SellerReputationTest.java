package com.essenza.draco.modules.sales.domain.storefront;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.essenza.draco.modules.sales.domain.model.storefront.SellerReputation;

class SellerReputationTest {

    @Test
    void fewSalesIsANewSellerWithoutLevel() {
        SellerReputation rep = SellerReputation.of(4, 0, 4, 4, 0);
        assertThat(rep.level()).isNull();
        assertThat(rep.sales()).isEqualTo(4);
        assertThat(SellerReputation.of(0, 0, 0, 0, 0).onTime()).isNull();
    }

    @Test
    void topLevelNeedsVolumeAndClean() {
        assertThat(SellerReputation.of(60, 1, 60, 59, 0).level()).isEqualTo(5);
        assertThat(SellerReputation.of(20, 0, 20, 20, 0).level()).isEqualTo(4);
    }

    @Test
    void theWorstMetricSetsTheLevel() {
        assertThat(SellerReputation.of(100, 0, 100, 85, 0).level()).isEqualTo(3); // despachos 85 %
        assertThat(SellerReputation.of(95, 5, 100, 100, 0).level()).isEqualTo(3); // cancela 5 %
        assertThat(SellerReputation.of(100, 0, 100, 100, 5).level()).isEqualTo(2); // reclamos 5 %
        assertThat(SellerReputation.of(80, 20, 100, 100, 0).level()).isEqualTo(1); // cancela 20 %
        assertThat(SellerReputation.of(100, 0, 100, 60, 0).level()).isEqualTo(1); // despachos 60 %
    }

    @Test
    void percentagesAndShownSales() {
        SellerReputation rep = SellerReputation.of(137, 3, 120, 114, 1);
        assertThat(rep.sales()).isEqualTo(100);
        assertThat(rep.onTime()).isEqualTo(95);
        assertThat(rep.cancelled()).isEqualTo(2);
        assertThat(rep.claims()).isEqualTo(1);
        assertThat(SellerReputation.of(9, 0, 0, 0, 0).sales()).isEqualTo(9);
        assertThat(SellerReputation.of(12_345, 0, 0, 0, 0).sales()).isEqualTo(10_000);
    }
}
