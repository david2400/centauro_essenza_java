package com.essenza.draco.modules.sales.application.output.gateway;

/** Configuración y firma de la pasarela de pruebas (sandbox). Lo implementa el adaptador de sandbox. */
public interface SandboxCheckout {

    /** El simulador está habilitado por configuración. */
    boolean isEnabled();

    /** URL pública del backend para armar la página del simulador. */
    String publicBaseUrl();

    /** Firma HMAC-SHA256 del cuerpo del webhook simulado. */
    String sign(String body);
}
