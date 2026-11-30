package com.essenza.draco.shared.storefront_cache;

import java.util.List;
import java.util.Set;

/**
 * Qué parte de la caché de la tienda pública (essenza-cliente-tienda) queda vieja cuando el panel cambia algo. Las
 * etiquetas son las de la tienda ({@code shared/services/storefront/cache-tags.ts}): {@code catalog} refresca listados
 * y fichas; {@code categories}, {@code brands} y {@code store} sus propias lecturas.
 *
 * <p>Va por ruta y no por servicio a propósito: cubre todos los caminos de escritura del panel (productos, variantes,
 * precios, stock, ofertas de vendedores, marcas, categorías, configuración de la tienda) sin tocar cada caso de uso, y
 * una ruta nueva bajo estos prefijos queda cubierta sola. Es grueso (refresca todo el catálogo, no un producto) pero
 * correcto: la tienda vuelve a pedir a draco solo cuando alguien visita la página.</p>
 *
 * <p>No incluye las compras ({@code /sales/orders}, pagos): bajarían la caché en cada venta. El stock que cambia por una
 * venta se ve al vencer la caché (30–60 s) y el checkout lo valida siempre contra la base.</p>
 */
public final class StorefrontCacheRules {

    private record Rule(String prefix, Set<String> tags) {
    }

    private static final List<Rule> RULES = List.of(
            new Rule("/catalog/brands", Set.of("brands", "catalog")),
            new Rule("/catalog/categories", Set.of("categories", "catalog")),
            new Rule("/catalog/subcategories", Set.of("categories", "catalog")),
            new Rule("/catalog/", Set.of("catalog")),
            new Rule("/product_details/", Set.of("catalog")),
            new Rule("/inventory/stock", Set.of("catalog")),
            new Rule("/inventory/purchase-orders", Set.of("catalog")),
            new Rule("/marketplace/offers", Set.of("catalog")),
            new Rule("/marketplace/sellers", Set.of("catalog")),
            new Rule("/reviews/", Set.of("catalog")),
            new Rule("/sales/storefront/questions", Set.of("catalog")),
            new Rule("/sales/storefront/setup", Set.of("store", "catalog")),
            new Rule("/sales/payment_methods", Set.of("store")),
            new Rule("/sales/stores", Set.of("store")));

    private StorefrontCacheRules() {
    }

    /**
     * Etiquetas a refrescar para una escritura exitosa en {@code path} (sin el prefijo /api/shop). Vacío si no afecta a
     * la tienda.
     */
    public static Set<String> tagsFor(String method, String path) {
        if (path == null || method == null || !isWrite(method)) {
            return Set.of();
        }
        String clean = path.endsWith("/") ? path : path + "/";
        for (Rule rule : RULES) {
            String prefix = rule.prefix().endsWith("/") ? rule.prefix() : rule.prefix() + "/";
            if (clean.startsWith(prefix)) {
                return rule.tags();
            }
        }
        return Set.of();
    }

    private static boolean isWrite(String method) {
        return switch (method) {
            case "POST", "PUT", "PATCH", "DELETE" -> true;
            default -> false;
        };
    }
}
