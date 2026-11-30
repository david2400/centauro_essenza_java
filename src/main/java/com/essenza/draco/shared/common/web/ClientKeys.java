package com.essenza.draco.shared.common.web;

import jakarta.servlet.http.HttpServletRequest;

/** IP del comprador para los límites de intentos: {@code X-Forwarded-For} solo detrás de un proxy de confianza. */
public final class ClientKeys {

    private ClientKeys() {
    }

    public static String of(HttpServletRequest http, boolean trustForwarded) {
        if (trustForwarded) {
            String forwarded = http.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                String first = forwarded.split(",")[0].trim();
                if (first.length() <= 45) {
                    return first;
                }
            }
        }
        return http.getRemoteAddr();
    }
}
