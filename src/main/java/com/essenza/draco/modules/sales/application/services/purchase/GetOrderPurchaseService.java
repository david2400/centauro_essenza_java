package com.essenza.draco.modules.sales.application.services.purchase;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.OrderPurchaseDto;
import com.essenza.draco.modules.sales.application.input.purchase.GetOrderPurchaseUseCase;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class GetOrderPurchaseService implements GetOrderPurchaseUseCase {

    private final PurchaseSupport support;

    public GetOrderPurchaseService(PurchaseSupport support) {
        this.support = support;
    }

    /** Compra y vendedor de una orden; 404 si la orden no es un subpedido de una compra de la empresa. */
    @Override
    @Transactional(readOnly = true)
    public OrderPurchaseDto ofOrder(long orderId) {
        RequestActor actor = support.actors.current().requireAny(PurchaseSupport.SALES_VIEW, PurchaseSupport.SALES_MANAGE);
        return support.purchases.linkOf(actor.companyId(), orderId)
                .map(link -> new OrderPurchaseDto(link.purchaseId(), link.purchaseNumber(), link.sellerId(), link.sellerName(),
                        "EXTERNAL".equals(link.sellerKind()), link.subOrders()))
                .orElseThrow(() -> new NotFoundException("La orden " + orderId + " no pertenece a una compra multivendedor."));
    }
}
