package com.essenza.draco.modules.sales.application.services.purchase;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.PurchaseDetailDto;
import com.essenza.draco.modules.sales.application.input.purchase.GetPurchaseUseCase;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class GetPurchaseService implements GetPurchaseUseCase {

    private final PurchaseSupport support;

    public GetPurchaseService(PurchaseSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public PurchaseDetailDto get(long purchaseId) {
        RequestActor actor = support.actors.current().requireAny(PurchaseSupport.SALES_VIEW, PurchaseSupport.SALES_MANAGE);
        return support.detail(support.purchases.find(actor.companyId(), purchaseId)
                .orElseThrow(() -> new NotFoundException("No se encontró la compra " + purchaseId + ".")));
    }
}
