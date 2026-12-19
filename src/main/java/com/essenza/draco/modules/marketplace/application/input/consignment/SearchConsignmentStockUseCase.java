package com.essenza.draco.modules.marketplace.application.input.consignment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.StockFilter;
import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.StockRowDto;

/** Saldo físico por vendedor, SKU y bodega. */
public interface SearchConsignmentStockUseCase {

    Page<StockRowDto> stock(StockFilter filter, Pageable pageable);
}
