package com.essenza.draco.modules.catalog.infrastructure.inbound.rest;

import java.util.Arrays;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.essenza.draco.modules.catalog.application.dto.lookup.ProductLookupDto;
import com.essenza.draco.modules.catalog.application.dto.lookup.ProductStatsDto;
import com.essenza.draco.modules.catalog.application.dto.lookup.SkuLookupDto;
import com.essenza.draco.modules.catalog.application.input.lookup.LookupBrandsUseCase;
import com.essenza.draco.modules.catalog.application.input.lookup.LookupCategoriesUseCase;
import com.essenza.draco.modules.catalog.application.input.lookup.LookupProductsUseCase;
import com.essenza.draco.modules.catalog.application.input.lookup.LookupSkusUseCase;
import com.essenza.draco.modules.catalog.application.input.lookup.LookupSubcategoriesUseCase;
import com.essenza.draco.modules.catalog.application.input.lookup.GetProductStatsUseCase;
import com.essenza.draco.shared.common.lookup.LookupOption;
import com.essenza.draco.shared.common.lookup.LookupRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Búsquedas ligeras para selectores asíncronos (Fase 6). Todas aceptan {@code q} (texto),
 * {@code ids} (ids separados por coma, para pintar el valor elegido; ignoran {@code q})
 * y {@code limit} (1–50, por defecto 20).
 */
@RestController
@Tag(name = "Catalog lookups")
public class CatalogLookupController {

    private final LookupProductsUseCase lookupProducts;
    private final LookupSkusUseCase lookupSkus;
    private final LookupBrandsUseCase lookupBrands;
    private final LookupCategoriesUseCase lookupCategories;
    private final LookupSubcategoriesUseCase lookupSubcategories;
    private final GetProductStatsUseCase productStats;

    public CatalogLookupController(LookupProductsUseCase lookupProducts, LookupSkusUseCase lookupSkus,
                                   LookupBrandsUseCase lookupBrands, LookupCategoriesUseCase lookupCategories,
                                   LookupSubcategoriesUseCase lookupSubcategories, GetProductStatsUseCase productStats) {
        this.lookupProducts = lookupProducts;
        this.lookupSkus = lookupSkus;
        this.lookupBrands = lookupBrands;
        this.lookupCategories = lookupCategories;
        this.lookupSubcategories = lookupSubcategories;
        this.productStats = productStats;
    }

    @Operation(summary = "Indicadores del catálogo",
            description = "Total, publicados, sin stock, stock bajo (≤ low_stock_threshold, 5) y valor del inventario a costo; "
                    + "low_stock_limit (8, máx. 50) productos con menos stock")
    @GetMapping("/catalog/products/stats")
    public ProductStatsDto productStats(@RequestParam(value = "low_stock_threshold", required = false) Integer threshold,
                                        @RequestParam(value = "low_stock_limit", required = false) Integer limit) {
        return productStats.stats(threshold, limit);
    }

    @Operation(summary = "Buscar productos", description = "Por nombre o slug; statuses=ACTIVE,DRAFT filtra por estado")
    @GetMapping("/catalog/products/lookup")
    public List<ProductLookupDto> products(@RequestParam(value = "q", required = false) String q,
                                           @RequestParam(value = "ids", required = false) String ids,
                                           @RequestParam(value = "limit", required = false) Integer limit,
                                           @RequestParam(value = "statuses", required = false) String statuses) {
        List<String> parsed = statuses == null || statuses.isBlank() ? List.of() : Arrays.asList(statuses.split(","));
        return lookupProducts.products(LookupRequest.of(q, ids, limit), parsed);
    }

    @Operation(summary = "Buscar SKUs", description = "Por código, código de barras, producto o variante, con precio y stock")
    @GetMapping("/catalog/skus/lookup")
    public List<SkuLookupDto> skus(@RequestParam(value = "q", required = false) String q,
                                   @RequestParam(value = "ids", required = false) String ids,
                                   @RequestParam(value = "limit", required = false) Integer limit,
                                   @RequestParam(value = "product_id", required = false) Long productId,
                                   @Parameter(description = "Solo SKUs activos de productos publicados")
                                   @RequestParam(value = "sellable_only", required = false, defaultValue = "false") boolean sellableOnly,
                                   @Parameter(description = "Existencias de una sola bodega (punto de venta)")
                                   @RequestParam(value = "warehouse_id", required = false) Long warehouseId) {
        return lookupSkus.skus(LookupRequest.of(q, ids, limit), productId, sellableOnly, warehouseId);
    }

    @Operation(summary = "Buscar marcas")
    @GetMapping("/catalog/brands/lookup")
    public List<LookupOption> brands(@RequestParam(value = "q", required = false) String q,
                                     @RequestParam(value = "ids", required = false) String ids,
                                     @RequestParam(value = "limit", required = false) Integer limit) {
        return lookupBrands.brands(LookupRequest.of(q, ids, limit));
    }

    @Operation(summary = "Buscar categorías")
    @GetMapping("/catalog/categories/lookup")
    public List<LookupOption> categories(@RequestParam(value = "q", required = false) String q,
                                         @RequestParam(value = "ids", required = false) String ids,
                                         @RequestParam(value = "limit", required = false) Integer limit) {
        return lookupCategories.categories(LookupRequest.of(q, ids, limit));
    }

    @Operation(summary = "Buscar subcategorías", description = "category_id limita a una categoría; hint = categoría")
    @GetMapping("/catalog/subcategories/lookup")
    public List<LookupOption> subcategories(@RequestParam(value = "q", required = false) String q,
                                            @RequestParam(value = "ids", required = false) String ids,
                                            @RequestParam(value = "limit", required = false) Integer limit,
                                            @RequestParam(value = "category_id", required = false) Long categoryId) {
        return lookupSubcategories.subcategories(LookupRequest.of(q, ids, limit), categoryId);
    }
}
