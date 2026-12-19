package com.essenza.draco.modules.sales.application.services.purchase;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.CreatePurchaseRequest;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.OrderPurchaseDto;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.PurchaseDetailDto;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.PurchaseSummaryDto;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.SkuOptionsDto;
import com.essenza.draco.modules.sales.application.input.purchase.CreatePurchaseUseCase;
import com.essenza.draco.modules.sales.application.input.purchase.GetOrderPurchaseUseCase;
import com.essenza.draco.modules.sales.application.input.purchase.GetPurchaseUseCase;
import com.essenza.draco.modules.sales.application.input.purchase.GetSkuPurchaseOptionsUseCase;
import com.essenza.draco.modules.sales.application.input.purchase.SearchPurchasesUseCase;
import com.essenza.draco.modules.sales.application.output.repository.PurchaseLedger.PurchaseFilter;

/**
 * Fachada delegante de la compra multivendedor: la lógica vive en los servicios por operación de
 * este paquete (las anotaciones transaccionales aplican ahí). Se conserva como bean porque
 * consumidores internos y pruebas la referencian por tipo; en producción Spring usa el constructor
 * con los servicios por operación.
 */
@Service
public class PurchaseService {

    public static final String SALES_VIEW = PurchaseSupport.SALES_VIEW;
    public static final String SALES_MANAGE = PurchaseSupport.SALES_MANAGE;

    private final CreatePurchaseUseCase createPurchase;
    private final SearchPurchasesUseCase searchPurchases;
    private final GetPurchaseUseCase getPurchase;
    private final GetOrderPurchaseUseCase getOrderPurchase;
    private final GetSkuPurchaseOptionsUseCase skuOptions;

    @Autowired
    public PurchaseService(CreatePurchaseUseCase createPurchase, SearchPurchasesUseCase searchPurchases,
                           GetPurchaseUseCase getPurchase, GetOrderPurchaseUseCase getOrderPurchase,
                           GetSkuPurchaseOptionsUseCase skuOptions) {
        this.createPurchase = createPurchase;
        this.searchPurchases = searchPurchases;
        this.getPurchase = getPurchase;
        this.getOrderPurchase = getOrderPurchase;
        this.skuOptions = skuOptions;
    }

    public PurchaseDetailDto create(CreatePurchaseRequest input) {
        return createPurchase.create(input);
    }

    public Page<PurchaseSummaryDto> search(PurchaseFilter filter, Pageable pageable) {
        return searchPurchases.search(filter, pageable);
    }

    public PurchaseDetailDto get(long purchaseId) {
        return getPurchase.get(purchaseId);
    }

    /** Compra y vendedor de una orden; 404 si la orden no es un subpedido de una compra de la empresa. */
    public OrderPurchaseDto ofOrder(long orderId) {
        return getOrderPurchase.ofOrder(orderId);
    }

    /** Quién vende el SKU: tienda propia (precio de catálogo) y ofertas activas en la moneda de venta. */
    public SkuOptionsDto skuOptions(long skuId) {
        return skuOptions.skuOptions(skuId);
    }
}
