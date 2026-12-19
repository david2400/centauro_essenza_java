package com.essenza.draco.modules.marketplace.application.service.consignment;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.OptionDto;
import com.essenza.draco.modules.marketplace.application.input.consignment.ListConsignmentWarehouseOptionsUseCase;

/** Bodegas activas elegibles para la consignación. */
@Service
public class ListConsignmentWarehouseOptionsService implements ListConsignmentWarehouseOptionsUseCase {

    private final ConsignmentSupport support;

    public ListConsignmentWarehouseOptionsService(ConsignmentSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OptionDto> warehouseOptions() {
        support.view();
        return support.store.warehouseOptions();
    }
}
