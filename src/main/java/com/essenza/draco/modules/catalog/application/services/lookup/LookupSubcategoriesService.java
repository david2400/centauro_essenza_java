package com.essenza.draco.modules.catalog.application.services.lookup;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.input.lookup.LookupSubcategoriesUseCase;
import com.essenza.draco.shared.common.lookup.LookupOption;
import com.essenza.draco.shared.common.lookup.LookupRequest;

@Service
public class LookupSubcategoriesService implements LookupSubcategoriesUseCase {

    private final CatalogLookupSupport support;

    public LookupSubcategoriesService(CatalogLookupSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupOption> subcategories(LookupRequest request, Long categoryId) {
        return support.query.subcategories(request, categoryId);
    }
}
