package com.essenza.draco.modules.sales.domain.storefront;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.modules.sales.domain.model.storefront.QuestionRules;

class QuestionRulesTest {

    @Test
    void cleansAndAcceptsNormalQuestions() {
        assertThat(QuestionRules.question("  ¿Viene   en talla\u0007 L?  ")).isEqualTo("¿Viene en talla L?");
        assertThat(QuestionRules.question("¿Cuánto mide de largo la talla 42? ¿Tiene 2 bolsillos?")).isNotBlank();
        assertThat(QuestionRules.answer("Sí, 72 cm.")).isEqualTo("Sí, 72 cm.");
    }

    @Test
    void rejectsContactData() {
        for (String text : new String[] {
                "Escríbeme a ana@correo.com por favor", "ana arroba correo.com sirve?", "Mi número 300 123 4567 llámame",
                "¿Tienes WhatsApp para hablar?", "Mira www.otratienda.com antes", "Sígueme en @tienda_barata ya",
                "Hablemos por insta mejor", "Visita https://x.co/promo hoy"}) {
            assertThat(QuestionRules.hasContactData(text)).as(text).isTrue();
        }
        assertThat(QuestionRules.hasContactData("¿Sirve para un 2024? Mide 30x40 cm")).isFalse();
        assertThatThrownBy(() -> QuestionRules.question("Llámame al 3001234567 hoy")).isInstanceOf(OrderRuleViolation.class)
                .hasMessageContaining("datos de contacto");
        assertThatThrownBy(() -> QuestionRules.answer("Compra en www.otra.com")).isInstanceOf(OrderRuleViolation.class);
    }

    @Test
    void lengthLimits() {
        assertThatThrownBy(() -> QuestionRules.question("¿Hay?")).isInstanceOf(OrderRuleViolation.class);
        assertThatThrownBy(() -> QuestionRules.question("a".repeat(501))).isInstanceOf(OrderRuleViolation.class);
        assertThatThrownBy(() -> QuestionRules.answer(" ")).isInstanceOf(OrderRuleViolation.class);
    }
}
