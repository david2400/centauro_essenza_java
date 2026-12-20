package com.essenza.draco.modules.marketplace.application.services.plan;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.PlanDtos.PlanDto;
import com.essenza.draco.modules.marketplace.application.input.plan.SearchPlansUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.PlanStore.PlanFilter;
import com.essenza.draco.modules.marketplace.application.output.repository.PlanStore.PlanRow;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Busca planes con paginado en servidor. */
@Service
public class SearchPlansService implements SearchPlansUseCase {

    private final PlanSupport support;
    private final ActorProvider actors;

    public SearchPlansService(PlanSupport support, ActorProvider actors) {
        this.support = support;
        this.actors = actors;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PlanDto> search(PlanFilter filter, Pageable pageable) {
        RequestActor actor = actors.current().requireAny(MarketplacePermissions.PLANS_VIEW, MarketplacePermissions.PLANS_ASSIGN);
        Page<PlanRow> page = support.plans.search(actor.companyId(), filter, pageable);
        Map<Long, Long> open = support.assignments.openCountByPlan(actor.companyId(),
                page.getContent().stream().map(r -> r.plan().id()).toList(), support.today());
        return new PageImpl<>(page.getContent().stream().map(r -> PlanSupport.toDto(r, open.getOrDefault(r.plan().id(), 0L))).toList(),
                pageable, page.getTotalElements());
    }
}
