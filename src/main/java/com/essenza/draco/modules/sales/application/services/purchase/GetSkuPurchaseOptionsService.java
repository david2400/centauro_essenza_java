package com.essenza.draco.modules.sales.application.services.purchase;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.OfferOptionDto;
import com.essenza.draco.modules.sales.application.dto.purchase.PurchaseDtos.SkuOptionsDto;
import com.essenza.draco.modules.sales.application.input.purchase.GetSkuPurchaseOptionsUseCase;
import com.essenza.draco.shared.common.catalog.SkuPricing.SkuSnapshot;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class GetSkuPurchaseOptionsService implements GetSkuPurchaseOptionsUseCase {

    private final PurchaseSupport support;

    public GetSkuPurchaseOptionsService(PurchaseSupport support) {
        this.support = support;
    }

    /** Quién vende el SKU: tienda propia (precio de catálogo) y ofertas activas en la moneda de venta. */
    @Override
    @Transactional(readOnly = true)
    public SkuOptionsDto skuOptions(long skuId) {
        RequestActor actor = support.actors.current().require(PurchaseSupport.SALES_MANAGE);
        SkuSnapshot sku = support.skus.resolve(null, skuId);
        List<OfferOptionDto> options = support.offers.forSale(actor.companyId(), skuId).stream()
                .filter(offer -> support.currency.equalsIgnoreCase(offer.currency()))
                .map(offer -> new OfferOptionDto(offer.offerId(), offer.sellerId(), offer.sellerName(), offer.price(),
                        offer.availableQuantity(), offer.handlingDays(), offer.condition()))
                .toList();
        return new SkuOptionsDto(sku.skuId(), sku.code(), sku.name(), sku.sellable(), sku.unitPrice(), support.currency,
                sku.sellable() ? options : List.of());
    }
}
