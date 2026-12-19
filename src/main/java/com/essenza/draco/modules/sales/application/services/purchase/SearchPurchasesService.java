package com.essenza.draco.modules.sales.application.services.purchase;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.PurchaseSummaryDto;
import com.essenza.draco.modules.sales.application.input.purchase.SearchPurchasesUseCase;
import com.essenza.draco.modules.sales.application.output.repository.PurchaseLedger.PurchaseFilter;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class SearchPurchasesService implements SearchPurchasesUseCase {

    private final PurchaseSupport support;

    public SearchPurchasesService(PurchaseSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PurchaseSummaryDto> search(PurchaseFilter filter, Pageable pageable) {
        RequestActor actor = support.actors.current().requireAny(PurchaseSupport.SALES_VIEW, PurchaseSupport.SALES_MANAGE);
        return support.purchases.search(actor.companyId(), filter, pageable).map(PurchaseSupport::summary);
    }
}
