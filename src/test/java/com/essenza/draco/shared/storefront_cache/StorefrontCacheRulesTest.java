package com.essenza.draco.shared.storefront_cache;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StorefrontCacheRulesTest {

    @Test
    void escriturasDelCatalogoRefrescanLaTienda() {
        assertThat(StorefrontCacheRules.tagsFor("PUT", "/catalog/products/12")).containsExactly("catalog");
        assertThat(StorefrontCacheRules.tagsFor("POST", "/catalog/products/12/variant-matrix")).containsExactly("catalog");
        assertThat(StorefrontCacheRules.tagsFor("DELETE", "/catalog/brands/3")).containsExactlyInAnyOrder("brands", "catalog");
        assertThat(StorefrontCacheRules.tagsFor("POST", "/catalog/categories")).containsExactlyInAnyOrder("categories", "catalog");
        assertThat(StorefrontCacheRules.tagsFor("POST", "/inventory/stock/movements")).containsExactly("catalog");
        assertThat(StorefrontCacheRules.tagsFor("PATCH", "/marketplace/offers/9/approve")).containsExactly("catalog");
        assertThat(StorefrontCacheRules.tagsFor("PUT", "/sales/storefront/setup")).containsExactlyInAnyOrder("store", "catalog");
        assertThat(StorefrontCacheRules.tagsFor("PUT", "/sales/payment_methods/1")).containsExactly("store");
    }

    @Test
    void lecturasVentasYRutasParecidasNoRefrescan() {
        assertThat(StorefrontCacheRules.tagsFor("GET", "/catalog/products")).isEmpty();
        assertThat(StorefrontCacheRules.tagsFor("POST", "/sales/orders")).isEmpty();
        assertThat(StorefrontCacheRules.tagsFor("POST", "/storefront/checkout")).isEmpty();
        assertThat(StorefrontCacheRules.tagsFor("POST", "/catalogx/products")).isEmpty();
        assertThat(StorefrontCacheRules.tagsFor("POST", "/sales/storesx")).isEmpty();
        assertThat(StorefrontCacheRules.tagsFor("POST", null)).isEmpty();
    }
}
