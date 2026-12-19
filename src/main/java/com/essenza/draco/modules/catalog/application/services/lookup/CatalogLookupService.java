package com.essenza.draco.modules.catalog.application.services.lookup;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.catalog.application.dto.lookup.ProductLookupDto;
import com.essenza.draco.modules.catalog.application.dto.lookup.SkuLookupDto;
import com.essenza.draco.modules.catalog.application.input.lookup.CatalogLookupUseCase;
import com.essenza.draco.modules.catalog.application.input.lookup.LookupBrandsUseCase;
import com.essenza.draco.modules.catalog.application.input.lookup.LookupCategoriesUseCase;
import com.essenza.draco.modules.catalog.application.input.lookup.LookupProductsUseCase;
import com.essenza.draco.modules.catalog.application.input.lookup.LookupSkusUseCase;
import com.essenza.draco.modules.catalog.application.input.lookup.LookupSubcategoriesUseCase;
import com.essenza.draco.modules.catalog.application.output.repository.CatalogLookupQuery;
import com.essenza.draco.shared.common.inventory.StockQuery;
import com.essenza.draco.shared.common.lookup.LookupOption;
import com.essenza.draco.shared.common.lookup.LookupRequest;

/**
 * Fachada delegante de los lookup del catálogo: la lógica vive en los servicios por operación de
 * este paquete (las anotaciones transaccionales aplican ahí). El constructor crudo existe para las
 * pruebas que arman el servicio a mano; en producción Spring usa el constructor con los servicios
 * por operación.
 */
@Service
public class CatalogLookupService implements CatalogLookupUseCase {

    private final LookupProductsUseCase lookupProducts;
    private final LookupSkusUseCase lookupSkus;
    private final LookupBrandsUseCase lookupBrands;
    private final LookupCategoriesUseCase lookupCategories;
    private final LookupSubcategoriesUseCase lookupSubcategories;

    @Autowired
    public CatalogLookupService(LookupProductsUseCase lookupProducts, LookupSkusUseCase lookupSkus,
                                LookupBrandsUseCase lookupBrands, LookupCategoriesUseCase lookupCategories,
                                LookupSubcategoriesUseCase lookupSubcategories) {
        this.lookupProducts = lookupProducts;
        this.lookupSkus = lookupSkus;
        this.lookupBrands = lookupBrands;
        this.lookupCategories = lookupCategories;
        this.lookupSubcategories = lookupSubcategories;
    }

    /** Constructor crudo para las pruebas que arman el servicio a mano. */
    public CatalogLookupService(CatalogLookupQuery query, StockQuery stock) {
        CatalogLookupSupport support = new CatalogLookupSupport(query, stock);
        this.lookupProducts = new LookupProductsService(support);
        this.lookupSkus = new LookupSkusService(support);
        this.lookupBrands = new LookupBrandsService(support);
        this.lookupCategories = new LookupCategoriesService(support);
        this.lookupSubcategories = new LookupSubcategoriesService(support);
    }

    @Override
    public List<ProductLookupDto> products(LookupRequest request, List<String> statuses) {
        return lookupProducts.products(request, statuses);
    }

    @Override
    public List<SkuLookupDto> skus(LookupRequest request, Long productId, boolean sellableOnly) {
        return lookupSkus.skus(request, productId, sellableOnly, null);
    }

    @Override
    public List<SkuLookupDto> skus(LookupRequest request, Long productId, boolean sellableOnly, Long warehouseId) {
        return lookupSkus.skus(request, productId, sellableOnly, warehouseId);
    }

    @Override
    public List<LookupOption> brands(LookupRequest request) {
        return lookupBrands.brands(request);
    }

    @Override
    public List<LookupOption> categories(LookupRequest request) {
        return lookupCategories.categories(request);
    }

    @Override
    public List<LookupOption> subcategories(LookupRequest request, Long categoryId) {
        return lookupSubcategories.subcategories(request, categoryId);
    }
}
