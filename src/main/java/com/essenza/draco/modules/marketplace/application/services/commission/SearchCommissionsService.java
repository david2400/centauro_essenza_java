package com.essenza.draco.modules.marketplace.application.services.commission;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.BillingDtos.CommissionDto;
import com.essenza.draco.modules.marketplace.application.input.commission.SearchCommissionsUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore.CommissionFilter;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Busca comisiones con paginado en servidor. */
@Service
public class SearchCommissionsService implements SearchCommissionsUseCase {

    private final CommissionStore commissions;
    private final ActorProvider actors;

    public SearchCommissionsService(CommissionStore commissions, ActorProvider actors) {
        this.commissions = commissions;
        this.actors = actors;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CommissionDto> search(CommissionFilter filter, Pageable pageable) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_VIEW);
        return commissions.search(actor.companyId(), filter, pageable).map(CommissionSupport::toDto);
    }
}
