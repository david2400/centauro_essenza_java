package com.essenza.draco.modules.catalog.application.services.lookup;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.dto.lookup.SkuLookupDto;
import com.essenza.draco.modules.catalog.application.input.lookup.LookupSkusUseCase;
import com.essenza.draco.shared.common.lookup.LookupRequest;

@Service
public class LookupSkusService implements LookupSkusUseCase {

    private final CatalogLookupSupport support;

    public LookupSkusService(CatalogLookupSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkuLookupDto> skus(LookupRequest request, Long productId, boolean sellableOnly, Long warehouseId) {
        return support.withStock(support.query.skus(request, productId, sellableOnly), warehouseId);
    }
}
