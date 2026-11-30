package com.essenza.draco.modules.sales.infrastructure.inbound.scheduling;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.essenza.draco.modules.sales.application.output.storefront.StorefrontSearchIndex;

/**
 * Reconstruye el índice del catálogo público ({@code storefront_product_search}) al arrancar (tras
 * {@code essenza.storefront.search-index.initial-delay}, 20 s) y luego cada {@code essenza.storefront.search-index.interval}
 * (5 min). Solo con la tienda encendida y una empresa configurada; se apaga con
 * {@code essenza.storefront.search-index.enabled=false} (el catálogo vuelve a las consultas en vivo).
 */
@Component
@ConditionalOnProperty(prefix = "essenza.storefront", name = "enabled", havingValue = "true")
public class StorefrontSearchIndexJob {

    private static final Logger log = LoggerFactory.getLogger(StorefrontSearchIndexJob.class);

    private final StorefrontSearchIndex index;
    private final Long companyId;
    private final String currency;
    /** Una corrida a la vez (si una tarda más que el intervalo, la siguiente espera). */
    private final AtomicBoolean running = new AtomicBoolean();

    public StorefrontSearchIndexJob(StorefrontSearchIndex index,
            @Value("${essenza.storefront.company-id:}") String companyId,
            @Value("${essenza.marketplace.catalog-currency:COP}") String currency) {
        this.index = index;
        this.companyId = companyId == null || companyId.isBlank() ? null : Long.valueOf(companyId.trim());
        this.currency = currency.trim().toUpperCase(Locale.ROOT);
    }

    @Scheduled(fixedDelayString = "${essenza.storefront.search-index.interval:PT5M}",
            initialDelayString = "${essenza.storefront.search-index.initial-delay:PT20S}")
    public void run() {
        if (companyId == null || !index.enabled() || !running.compareAndSet(false, true)) {
            return;
        }
        try {
            index.rebuild(companyId, currency);
        } catch (RuntimeException ex) {
            // Sin índice (o con el anterior) el catálogo sigue respondiendo; se reintenta en la próxima corrida.
            log.warn("No se pudo reconstruir el índice del catálogo: {}", ex.getMessage());
        } finally {
            running.set(false);
        }
    }
}
