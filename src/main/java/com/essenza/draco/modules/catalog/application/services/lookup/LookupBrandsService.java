package com.essenza.draco.modules.catalog.application.services.lookup;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.input.lookup.LookupBrandsUseCase;
import com.essenza.draco.shared.common.lookup.LookupOption;
import com.essenza.draco.shared.common.lookup.LookupRequest;

@Service
public class LookupBrandsService implements LookupBrandsUseCase {

    private final CatalogLookupSupport support;

    public LookupBrandsService(CatalogLookupSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupOption> brands(LookupRequest request) {
        return support.query.brands(request);
    }
}
