package com.essenza.draco.modules.catalog.application.input.lookup;

import java.util.List;

import com.essenza.draco.shared.common.lookup.LookupOption;
import com.essenza.draco.shared.common.lookup.LookupRequest;

/** Categorías para autocompletar. */
public interface LookupCategoriesUseCase {

    List<LookupOption> categories(LookupRequest request);
}
