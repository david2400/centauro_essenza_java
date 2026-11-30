package com.essenza.draco.shared.storefront_cache;

import java.io.IOException;
import java.util.Set;

import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Después de cada escritura exitosa (2xx) del panel sobre el catálogo, pide refrescar la caché de la tienda
 * ({@link StorefrontCacheRules}). Solo anota las etiquetas: el envío lo hace {@link StorefrontRevalidator} aparte.
 */
public class StorefrontCacheFilter extends OncePerRequestFilter {

    private static final String API_PREFIX = "/api/shop";

    private final StorefrontRevalidator revalidator;

    public StorefrontCacheFilter(StorefrontRevalidator revalidator) {
        this.revalidator = revalidator;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return "GET".equals(request.getMethod()) || "HEAD".equals(request.getMethod()) || "OPTIONS".equals(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        chain.doFilter(request, response);
        int status = response.getStatus();
        if (status < 200 || status >= 300) {
            return;
        }
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.startsWith(API_PREFIX)) {
            path = path.substring(API_PREFIX.length());
        }
        Set<String> tags = StorefrontCacheRules.tagsFor(request.getMethod(), path);
        if (!tags.isEmpty()) {
            revalidator.request(tags);
        }
    }
}
