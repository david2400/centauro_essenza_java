package com.essenza.draco.modules.catalog.application.input.lookup;

import java.util.List;

import com.essenza.draco.shared.common.lookup.LookupOption;
import com.essenza.draco.shared.common.lookup.LookupRequest;

/** Marcas para autocompletar. */
public interface LookupBrandsUseCase {

    List<LookupOption> brands(LookupRequest request);
}
