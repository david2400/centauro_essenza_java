package com.essenza.draco.shared.storefront_cache;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import jakarta.servlet.http.HttpServletResponse;

class StorefrontCacheFilterTest {

    private StorefrontRevalidatorTest.Fake run(String method, String uri, int status) throws Exception {
        StorefrontRevalidatorTest.Fake fake = new StorefrontRevalidatorTest.Fake();
        StorefrontCacheFilter filter = new StorefrontCacheFilter(fake);
        MockHttpServletRequest request = new MockHttpServletRequest(method, uri);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain() {
            @Override
            public void doFilter(jakarta.servlet.ServletRequest req, jakarta.servlet.ServletResponse res) {
                ((HttpServletResponse) res).setStatus(status);
            }
        });
        return fake;
    }

    @Test
    void anotaSoloEscriturasExitosasDelCatalogo() throws Exception {
        assertThat(run("PUT", "/api/shop/catalog/products/5", 200).pending()).containsExactly("catalog");
        assertThat(run("PUT", "/api/shop/catalog/products/5", 400).pending()).isEmpty();
        assertThat(run("PUT", "/api/shop/catalog/products/5", 403).pending()).isEmpty();
        assertThat(run("GET", "/api/shop/catalog/products", 200).pending()).isEmpty();
        assertThat(run("POST", "/api/shop/sales/orders", 201).pending()).isEmpty();
    }
}
