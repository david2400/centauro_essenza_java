package com.essenza.draco.modules.sales.application.services.order;

import java.util.Locale;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.output.directory.PersonDirectory;
import com.essenza.draco.modules.sales.application.output.repository.OrderInsights;
import com.essenza.draco.modules.sales.application.output.repository.OrderLedger;

/**
 * Lógica compartida de las consultas de órdenes: equivalencia de tipos de documento entre la
 * tienda y access_control.
 */
@Service
public class OrderInsightsSupport {

    static final java.util.regex.Pattern EMAIL = java.util.regex.Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$");

    final OrderInsights insights;
    final OrderLedger ledger;
    final PersonDirectory directory;

    public OrderInsightsSupport(OrderInsights insights, OrderLedger ledger, PersonDirectory directory) {
        this.insights = insights;
        this.ledger = ledger;
        this.directory = directory;
    }

    /** Tipo de documento de la tienda al código de access_control (2 letras). */
    static String centralDocType(String storeType) {
        if (storeType == null || storeType.isBlank()) {
            return null;
        }
        String value = storeType.trim().toUpperCase(Locale.ROOT);
        return switch (value) {
            case "NIT" -> "NI";
            case "PEP" -> "PE";
            default -> value;
        };
    }

    /** Tipos de documento de access_control (2 letras) a los de la tienda. */
    static String storeDocType(String centralType) {
        if (centralType == null || centralType.isBlank()) {
            return null;
        }
        String value = centralType.trim().toUpperCase(Locale.ROOT);
        return switch (value) {
            case "NI", "NT", "NIT" -> "NIT";
            case "PE", "PEP" -> "PEP";
            case "CC", "CE", "TI", "PP" -> value;
            default -> null;
        };
    }
}
