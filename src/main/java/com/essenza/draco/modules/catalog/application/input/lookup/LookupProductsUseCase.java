package com.essenza.draco.modules.catalog.application.input.lookup;

import java.util.List;

import com.essenza.draco.modules.catalog.domain.dto.lookup.ProductLookupDto;
import com.essenza.draco.shared.common.lookup.LookupRequest;

/** Productos para autocompletar, filtrados por estados válidos. */
public interface LookupProductsUseCase {

    List<ProductLookupDto> products(LookupRequest request, List<String> statuses);
}
