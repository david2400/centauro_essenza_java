package com.essenza.draco.modules.marketplace.application.services.seller_account;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore.LedgerRow;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.SellerRow;
import com.essenza.draco.modules.marketplace.application.services.AgreedTerms;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.RequestActor;

/** Lógica compartida del estado de cuenta: vendedor externo, moneda, fechas y claves de operación. */
@Component
public class SellerAccountSupport {

    public static final BigDecimal MAX_AMOUNT = new BigDecimal("1000000000");

    private final SellerStore sellers;
    private final SellerLedgerStore ledger;
    private final AssignmentStore assignments;
    private final Clock clock;

    public SellerAccountSupport(SellerStore sellers, SellerLedgerStore ledger, AssignmentStore assignments,
                                Clock marketplaceClock) {
        this.sellers = sellers;
        this.ledger = ledger;
        this.assignments = assignments;
        this.clock = marketplaceClock;
    }

    public SellerRow seller(RequestActor actor, long sellerId, boolean forUpdate) {
        SellerRow seller = sellers.find(actor.companyId(), sellerId, forUpdate)
                .orElseThrow(() -> new NotFoundException("No se encontró el vendedor " + sellerId + "."));
        MarketplaceRuleViolation.check("EXTERNAL".equals(seller.profile().kind().name()),
                "El vendedor propio no tiene estado de cuenta con la plataforma.");
        return seller;
    }

    public String currencyOf(RequestActor actor, long sellerId) {
        List<LedgerRow> rows = ledger.entries(actor.companyId(), sellerId);
        if (!rows.isEmpty()) {
            return rows.get(0).currency();
        }
        return AgreedTerms.on(assignments, actor.companyId(), sellerId, LocalDate.now(clock))
                .map(t -> t.terms().currency()).orElse("COP");
    }

    public LocalDate dateOf(LocalDate value) {
        LocalDate today = LocalDate.now(clock);
        LocalDate date = value == null ? today : value;
        MarketplaceRuleViolation.check(!date.isAfter(today), "La fecha no puede ser futura.");
        MarketplaceRuleViolation.check(!date.isBefore(today.minusYears(2)), "La fecha es demasiado antigua.");
        return date;
    }

    /** Clave del cliente (para no duplicar con doble clic) o una nueva si no envía. */
    public static String key(String value) {
        if (value == null || value.isBlank()) {
            return UUID.randomUUID().toString();
        }
        String clean = value.trim();
        MarketplaceRuleViolation.check(clean.matches("[A-Za-z0-9-]{8,64}"), "Clave de operación no válida.");
        return clean;
    }

    public static String clip(String value, int max) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String text = value.strip();
        return text.length() > max ? text.substring(0, max) : text;
    }

    public Clock clock() {
        return clock;
    }
}
