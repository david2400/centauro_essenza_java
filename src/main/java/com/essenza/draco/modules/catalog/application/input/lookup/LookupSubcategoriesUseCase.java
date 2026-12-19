package com.essenza.draco.modules.catalog.application.input.lookup;

import java.util.List;

import com.essenza.draco.shared.common.lookup.LookupOption;
import com.essenza.draco.shared.common.lookup.LookupRequest;

/** Subcategorías de una categoría para autocompletar. */
public interface LookupSubcategoriesUseCase {

    List<LookupOption> subcategories(LookupRequest request, Long categoryId);
}
