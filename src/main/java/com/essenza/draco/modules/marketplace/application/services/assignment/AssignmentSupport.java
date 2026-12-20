package com.essenza.draco.modules.marketplace.application.services.assignment;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.essenza.draco.modules.marketplace.domain.dto.PlanDtos.AssignmentDto;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore.AssignmentRow;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.SellerRow;
import com.essenza.draco.modules.marketplace.application.services.TermsMapper;
import com.essenza.draco.modules.marketplace.application.services.seller.SellerSupport;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.RequestActor;

/** Lógica compartida de asignaciones: vendedor, fecha y armado del DTO con su estado al día. */
@Component
public class AssignmentSupport {

    private final SellerStore sellers;
    private final Clock clock;

    public AssignmentSupport(SellerStore sellers, Clock marketplaceClock) {
        this.sellers = sellers;
        this.clock = marketplaceClock;
    }

    public SellerRow seller(RequestActor actor, long sellerId, boolean forUpdate) {
        return sellers.find(actor.companyId(), sellerId, forUpdate)
                .orElseThrow(() -> new NotFoundException("Vendedor " + sellerId + " no encontrado."));
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    public Clock clock() {
        return clock;
    }

    public static AssignmentDto toDto(AssignmentRow a, LocalDate today) {
        return new AssignmentDto(a.id(), a.planId(), a.planCode(), a.planName(), a.planVersion(), a.startsOn(), a.endsOn(),
                SellerSupport.period(a).stateOn(today).name(), a.overrideCommissionPercent(), a.overrideMonthlyFee(),
                a.overrideReason(), a.overrideApprovedBy(), TermsMapper.fromJson(a.agreedTermsJson()), a.notes(),
                a.cancelledAt(), a.cancelledBy(), a.cancelReason(), a.createdAt(), a.createdBy());
    }
}
