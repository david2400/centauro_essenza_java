package com.essenza.draco.modules.catalog.application.input.lookup;

import java.util.List;

import com.essenza.draco.modules.catalog.application.dto.lookup.SkuLookupDto;
import com.essenza.draco.shared.common.lookup.LookupRequest;

/** SKUs para autocompletar con existencias y disponible por bodega. */
public interface LookupSkusUseCase {

    List<SkuLookupDto> skus(LookupRequest request, Long productId, boolean sellableOnly, Long warehouseId);
}
