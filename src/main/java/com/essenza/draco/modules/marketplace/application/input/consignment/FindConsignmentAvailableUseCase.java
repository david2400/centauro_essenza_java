package com.essenza.draco.modules.marketplace.application.input.consignment;


/** Unidades disponibles en consignación de un SKU de un vendedor. */
public interface FindConsignmentAvailableUseCase {

    int availableFor(long companyId, long sellerId, long skuId);
}
