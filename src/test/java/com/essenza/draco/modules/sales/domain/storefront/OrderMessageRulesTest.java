package com.essenza.draco.modules.sales.domain.storefront;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.modules.sales.domain.model.storefront.OrderMessageRules;

class OrderMessageRulesTest {

    @Test
    void cleansAndBlocksContactData() {
        assertThat(OrderMessageRules.message("  ¿Cuándo   llega?  ")).isEqualTo("¿Cuándo llega?");
        assertThatThrownBy(() -> OrderMessageRules.message("Escríbeme al 300 123 4567")).isInstanceOf(OrderRuleViolation.class)
                .hasMessageContaining("datos de contacto");
        assertThatThrownBy(() -> OrderMessageRules.message(" ")).isInstanceOf(OrderRuleViolation.class);
        assertThatThrownBy(() -> OrderMessageRules.message("a".repeat(1001))).isInstanceOf(OrderRuleViolation.class);
    }
}
