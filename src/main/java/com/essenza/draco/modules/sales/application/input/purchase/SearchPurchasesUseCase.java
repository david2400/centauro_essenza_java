package com.essenza.draco.modules.sales.application.input.purchase;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.PurchaseSummaryDto;
import com.essenza.draco.modules.sales.application.output.repository.PurchaseLedger.PurchaseFilter;

/** Compras de la empresa con filtros (paginado). */
public interface SearchPurchasesUseCase {

    Page<PurchaseSummaryDto> search(PurchaseFilter filter, Pageable pageable);
}
