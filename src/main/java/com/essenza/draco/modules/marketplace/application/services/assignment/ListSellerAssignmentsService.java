package com.essenza.draco.modules.marketplace.application.services.assignment;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.PlanDtos.AssignmentDto;
import com.essenza.draco.modules.marketplace.application.input.assignment.ListSellerAssignmentsUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Vigencias de planes del vendedor: programadas, vigente, terminadas y canceladas. */
@Service
public class ListSellerAssignmentsService implements ListSellerAssignmentsUseCase {

    private final AssignmentStore assignments;
    private final ActorProvider actors;
    private final AssignmentSupport support;

    public ListSellerAssignmentsService(AssignmentStore assignments, ActorProvider actors, AssignmentSupport support) {
        this.assignments = assignments;
        this.actors = actors;
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentDto> list(long sellerId) {
        RequestActor actor = actors.current().require(MarketplacePermissions.SELLERS_VIEW);
        support.seller(actor, sellerId, false);
        LocalDate today = support.today();
        return assignments.bySeller(actor.companyId(), sellerId).stream().map(a -> AssignmentSupport.toDto(a, today)).toList();
    }
}
