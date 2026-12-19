package com.essenza.draco.modules.marketplace.application.service.consignment;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.OptionDto;
import com.essenza.draco.modules.marketplace.application.input.consignment.ListConsignmentSellerOptionsUseCase;

/** Vendedores externos elegibles para la consignación. */
@Service
public class ListConsignmentSellerOptionsService implements ListConsignmentSellerOptionsUseCase {

    private final ConsignmentSupport support;

    public ListConsignmentSellerOptionsService(ConsignmentSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OptionDto> sellerOptions() {
        return support.store.sellerOptions(support.view().companyId());
    }
}
