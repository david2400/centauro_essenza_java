package com.essenza.draco.modules.marketplace.application.services.seller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.SellerSummaryDto;
import com.essenza.draco.modules.marketplace.application.input.seller.SearchSellersUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore.AssignmentRow;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.SellerFilter;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.SellerRow;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Busca vendedores con paginado en servidor, incluyendo el plan vigente o programado. */
@Service
public class SearchSellersService implements SearchSellersUseCase {

    private final SellerStore sellers;
    private final AssignmentStore assignments;
    private final ActorProvider actors;
    private final SellerSupport support;

    public SearchSellersService(SellerStore sellers, AssignmentStore assignments, ActorProvider actors,
                                SellerSupport support) {
        this.sellers = sellers;
        this.assignments = assignments;
        this.actors = actors;
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SellerSummaryDto> search(SellerFilter filter, Pageable pageable) {
        RequestActor actor = actors.current().require(MarketplacePermissions.SELLERS_VIEW);
        Page<SellerRow> page = sellers.search(actor.companyId(), filter, pageable);
        LocalDate today = support.today();
        Map<Long, List<AssignmentRow>> open = assignments.openFor(actor.companyId(),
                page.getContent().stream().map(SellerRow::id).toList(), today);
        List<SellerSummaryDto> content = page.getContent().stream()
                .map(row -> SellerSupport.summary(row, open.getOrDefault(row.id(), List.of()), today)).toList();
        return new PageImpl<>(content, pageable, page.getTotalElements());
    }
}
