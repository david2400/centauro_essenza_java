package com.essenza.draco.modules.marketplace.application.service.commission;

import org.springframework.stereotype.Component;

import com.essenza.draco.modules.marketplace.application.input.commission.RecordSaleChangeUseCase;
import com.essenza.draco.shared.common.marketplace.SellerCommissions;

/** Adaptador del contrato con ventas: cada cambio de estado se registra por el caso de uso correspondiente. */
@Component
public class SellerCommissionsAdapter implements SellerCommissions {

    private final RecordSaleChangeUseCase saleChanges;

    public SellerCommissionsAdapter(RecordSaleChangeUseCase saleChanges) {
        this.saleChanges = saleChanges;
    }

    @Override
    public void orderChanged(SaleChange change) {
        saleChanges.orderChanged(change);
    }
}
