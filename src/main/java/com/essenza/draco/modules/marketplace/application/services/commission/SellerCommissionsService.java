package com.essenza.draco.modules.marketplace.application.services.commission;

import org.springframework.stereotype.Component;

import com.essenza.draco.modules.marketplace.application.input.commission.RecordSaleChangeUseCase;
import com.essenza.draco.shared.common.marketplace.SellerCommissions;

/** Adaptador del contrato con ventas: cada cambio de estado se registra por el caso de uso correspondiente. */
@Component
public class SellerCommissionsService implements SellerCommissions {

    private final RecordSaleChangeUseCase saleChanges;

    public SellerCommissionsService(RecordSaleChangeUseCase saleChanges) {
        this.saleChanges = saleChanges;
    }

    @Override
    public void orderChanged(SaleChange change) {
        saleChanges.orderChanged(change);
    }
}
