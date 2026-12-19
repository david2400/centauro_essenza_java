package com.essenza.draco.modules.marketplace.application.input.consignment;

import java.util.List;

import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.OptionDto;

/** Bodegas activas elegibles para la consignación. */
public interface ListConsignmentWarehouseOptionsUseCase {

    List<OptionDto> warehouseOptions();
}
