package com.essenza.draco.shared.storefront_cache;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * Refresco al instante de la caché de la tienda pública cuando el panel cambia el catálogo.
 *
 * <p>Se activa con {@code essenza.storefront.revalidate.url} (p. ej. http://localhost:3000/api/revalidate) y
 * {@code essenza.storefront.revalidate.secret} (el mismo REVALIDATE_SECRET de la tienda, 32+ caracteres). Sin alguno
 * de los dos queda apagado y la tienda se actualiza al vencer su caché.</p>
 */
@Configuration
@EnableScheduling
public class StorefrontCacheConfig {

    private static final Logger log = LoggerFactory.getLogger(StorefrontCacheConfig.class);

    private final StorefrontRevalidator revalidator;

    public StorefrontCacheConfig(@Value("${essenza.storefront.revalidate.url:}") String url,
                                 @Value("${essenza.storefront.revalidate.secret:}") String secret,
                                 @Value("${essenza.storefront.revalidate.timeout:PT3S}") Duration timeout) {
        String cleanUrl = url == null ? "" : url.trim();
        String cleanSecret = secret == null ? "" : secret.trim();
        if (cleanUrl.isEmpty() || cleanSecret.length() < 32) {
            if (!cleanUrl.isEmpty()) {
                log.warn("Caché de la tienda: falta essenza.storefront.revalidate.secret (32+ caracteres); aviso apagado");
            }
            this.revalidator = null;
        } else {
            this.revalidator = new StorefrontRevalidator(cleanUrl, cleanSecret, timeout);
            log.info("Caché de la tienda: se avisará a {} al cambiar el catálogo", cleanUrl);
        }
    }

    @Bean
    public FilterRegistrationBean<StorefrontCacheFilter> storefrontCacheFilter() {
        FilterRegistrationBean<StorefrontCacheFilter> registration =
                new FilterRegistrationBean<>(new StorefrontCacheFilter(revalidator));
        // Apagado (sin URL o secreto): el filtro no se registra en el servidor.
        registration.setEnabled(revalidator != null);
        registration.setName("storefrontCacheFilter");
        // Después del id de petición y de la seguridad: solo cuenta lo que realmente se guardó.
        registration.setOrder(Ordered.LOWEST_PRECEDENCE - 10);
        registration.addUrlPatterns("/*");
        return registration;
    }

    @Scheduled(fixedDelayString = "${essenza.storefront.revalidate.debounce:PT5S}", initialDelayString = "PT30S")
    public void flush() {
        if (revalidator != null) {
            revalidator.flush();
        }
    }
}
