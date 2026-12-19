package com.essenza.draco.modules.marketplace.application.service.consignment;

import java.time.Clock;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.StockFilter;
import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.StockRowDto;
import com.essenza.draco.modules.marketplace.application.input.consignment.SearchConsignmentStockUseCase;
import com.essenza.draco.shared.security.RequestActor;

/** Saldo físico por vendedor, SKU y bodega. */
@Service
public class SearchConsignmentStockService implements SearchConsignmentStockUseCase {

    private final ConsignmentSupport support;
    private final Clock clock;

    public SearchConsignmentStockService(ConsignmentSupport support, Clock marketplaceClock) {
        this.support = support;
        this.clock = marketplaceClock;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StockRowDto> stock(StockFilter filter, Pageable pageable) {
        RequestActor actor = support.view();
        return support.store.searchStock(actor.companyId(), filter, clock.instant(), pageable);
    }
}
