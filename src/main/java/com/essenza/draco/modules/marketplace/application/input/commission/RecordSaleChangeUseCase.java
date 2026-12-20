package com.essenza.draco.modules.marketplace.application.input.commission;

import com.essenza.draco.shared.common.marketplace.SellerCommissions.SaleChange;

/** Registra el efecto de cada cambio de estado de una venta de vendedor externo (dentro de la transacción de ventas). */
public interface RecordSaleChangeUseCase {

    void orderChanged(SaleChange change);
}
