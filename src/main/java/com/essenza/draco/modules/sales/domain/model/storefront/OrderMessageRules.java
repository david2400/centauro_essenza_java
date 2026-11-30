package com.essenza.draco.modules.sales.domain.model.storefront;

import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;

/**
 * Mensajes de la compra entre el comprador y la tienda (que responde por sí o por el vendedor). Como las preguntas, no
 * llevan datos de contacto: la compra, el reclamo y la garantía pasan por la tienda.
 */
public final class OrderMessageRules {

    public static final int MIN = 2;
    public static final int MAX = 1000;
    /** Mensajes por subpedido: más es abuso (la conversación sigue por PQRS o reclamo). */
    public static final int MAX_PER_ORDER = 200;

    public enum Author {
        BUYER, STORE
    }

    private OrderMessageRules() {
    }

    public static String message(String text) {
        String s = QuestionRules.clean(text);
        if (s.length() < MIN) {
            throw new OrderRuleViolation("Escribe tu mensaje.");
        }
        if (s.length() > MAX) {
            throw new OrderRuleViolation("El mensaje puede tener hasta " + MAX + " caracteres.");
        }
        if (QuestionRules.hasContactData(s)) {
            throw new OrderRuleViolation(QuestionRules.CONTACT_MESSAGE);
        }
        return s;
    }
}
