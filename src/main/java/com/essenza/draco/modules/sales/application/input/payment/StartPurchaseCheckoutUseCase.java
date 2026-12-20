package com.essenza.draco.modules.sales.application.input.payment;

import com.essenza.draco.modules.sales.domain.dto.payment.PurchaseCheckoutDto;
import com.essenza.draco.modules.sales.domain.dto.payment.StartPurchaseCheckoutDto;

/**
 * Pago en línea de una compra multivendedor: un solo link por el saldo de todos sus subpedidos
 * (también los de vendedores externos: los cobra la tienda y les liquida). VENTAS.GESTIONAR.
 */
public interface StartPurchaseCheckoutUseCase {

    PurchaseCheckoutDto start(long purchaseId, StartPurchaseCheckoutDto input);
}
