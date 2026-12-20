package com.essenza.draco.modules.sales.application.input.payment;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Simulador de la pasarela de pagos: la página de pago de pruebas y la decisión (aprobar o rechazar),
 * que entra por el mismo camino que un webhook real (firmado). Solo para ambientes de prueba.
 */
public interface SimulateSandboxPaymentUseCase {

    /**
     * HTML de la página de pago del simulador; vacío cuando el simulador está apagado o la referencia no es válida
     * (el controlador responde 404).
     */
    Optional<String> checkoutPage(String reference, BigDecimal amount, Long orderId, String returnUrl);

    /**
     * Aplica la decisión como webhook firmado. Vacío si el simulador está apagado o la referencia no es válida;
     * en otro caso el estado aplicado y la URL de retorno ya con los parámetros del pago
     * ({@code null} si no hay retorno válido, para mostrar el mensaje de cierre).
     */
    Optional<Decision> decide(String reference, String decision, BigDecimal amount, String returnUrl);

    record Decision(String status, String redirectUrl) {
    }
}
