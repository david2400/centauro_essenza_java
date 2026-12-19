package com.essenza.draco.modules.catalog.application.services.lookup;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.input.lookup.LookupCategoriesUseCase;
import com.essenza.draco.shared.common.lookup.LookupOption;
import com.essenza.draco.shared.common.lookup.LookupRequest;

@Service
public class LookupCategoriesService implements LookupCategoriesUseCase {

    private final CatalogLookupSupport support;

    public LookupCategoriesService(CatalogLookupSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupOption> categories(LookupRequest request) {
        return support.query.categories(request);
    }
}
