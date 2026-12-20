package com.essenza.draco.modules.marketplace.application.services.plan;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.domain.dto.PlanDtos.PlanDto;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.PlanStore;
import com.essenza.draco.modules.marketplace.application.output.repository.PlanStore.PlanRow;
import com.essenza.draco.modules.marketplace.application.services.TermsMapper;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.plan.CommercialPlan;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.RequestActor;

/** Lógica compartida de los planes comerciales: carga con empresa del actor, control de versión y armado del DTO. */
@Service
public class PlanSupport {

    static final String SIMULATION_NOTICE = "Simulación informativa: no genera cargos, facturas ni cobros.";

    final PlanStore plans;
    final AssignmentStore assignments;
    final Clock clock;

    public PlanSupport(PlanStore plans, AssignmentStore assignments, Clock marketplaceClock) {
        this.plans = plans;
        this.assignments = assignments;
        this.clock = marketplaceClock;
    }

    PlanDto detail(RequestActor actor, long id) {
        PlanRow row = load(actor, id, false);
        long open = assignments.openCountByPlan(actor.companyId(), List.of(id), today()).getOrDefault(id, 0L);
        return toDto(row, open);
    }

    PlanRow load(RequestActor actor, long id, boolean forUpdate) {
        return plans.find(actor.companyId(), id, forUpdate)
                .orElseThrow(() -> new NotFoundException("Plan " + id + " no encontrado."));
    }

    static void checkLock(PlanRow row, Integer lockVersion) {
        MarketplaceRuleViolation.check(lockVersion != null, "Falta lock_version (concurrencia).");
        if (row.lockVersion() != lockVersion) {
            throw stale();
        }
    }

    static ConflictException stale() {
        return new ConflictException("El plan cambió mientras lo editabas. Recarga e intenta de nuevo.");
    }

    LocalDate today() {
        return LocalDate.now(clock);
    }

    static PlanDto toDto(PlanRow r, long openAssignments) {
        CommercialPlan p = r.plan();
        return new PlanDto(p.id(), p.code(), p.version(), p.name(), p.description(), p.status().name(),
                TermsMapper.toDto(p.terms()), p.validFrom(), p.validTo(), openAssignments, r.publishedAt(),
                r.publishedBy(), r.lockVersion(), r.createdAt(), r.createdBy(), r.updatedAt(), r.updatedBy());
    }
}
