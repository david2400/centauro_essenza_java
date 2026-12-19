package com.essenza.draco.modules.marketplace.application.input.consignment;

import java.util.List;

import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.OptionDto;

/** Vendedores externos elegibles para la consignación. */
public interface ListConsignmentSellerOptionsUseCase {

    List<OptionDto> sellerOptions();
}
