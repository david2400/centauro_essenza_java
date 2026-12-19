package com.essenza.draco.modules.catalog.application.services.lookup;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.dto.lookup.ProductLookupDto;
import com.essenza.draco.modules.catalog.application.input.lookup.LookupProductsUseCase;
import com.essenza.draco.shared.common.lookup.LookupRequest;

@Service
public class LookupProductsService implements LookupProductsUseCase {

    private final CatalogLookupSupport support;

    public LookupProductsService(CatalogLookupSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductLookupDto> products(LookupRequest request, List<String> statuses) {
        List<String> valid = statuses == null ? List.of()
                : statuses.stream().map(String::trim).map(String::toUpperCase).filter(CatalogLookupSupport.STATUSES::contains)
                        .distinct().toList();
        return support.query.products(request, valid);
    }
}
