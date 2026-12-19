package com.essenza.draco.modules.marketplace.application.service.plan;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.SimulationDto;
import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.SimulationRequest;
import com.essenza.draco.modules.marketplace.application.input.plan.SimulatePlanUseCase;
import com.essenza.draco.modules.marketplace.domain.plan.PlanSimulation;
import com.essenza.draco.modules.marketplace.domain.plan.PlanTerms;
import com.essenza.draco.modules.marketplace.domain.plan.SaleAmounts;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Simulación con las mismas reglas del cálculo real. No escribe nada. */
@Service
public class SimulatePlanService implements SimulatePlanUseCase {

    private final PlanSupport support;
    private final ActorProvider actors;

    public SimulatePlanService(PlanSupport support, ActorProvider actors) {
        this.support = support;
        this.actors = actors;
    }

    @Override
    @Transactional(readOnly = true)
    public SimulationDto simulate(long id, SimulationRequest request) {
        RequestActor actor = actors.current().requireAny(MarketplacePermissions.PLANS_VIEW, MarketplacePermissions.PLANS_ASSIGN);
        PlanTerms terms = support.load(actor, id, false).plan().terms()
                .withOverrides(request.overrideCommissionPercent(), request.overrideMonthlyFee());
        SaleAmounts sale = SaleAmounts.of(terms.currency(), request.itemsSubtotal(), request.discount(), request.shipping(),
                request.taxes());
        PlanSimulation sim = PlanSimulation.of(terms, sale, request.salesPerMonth() == null ? 1 : request.salesPerMonth());
        return new SimulationDto(true, PlanSupport.SIMULATION_NOTICE, sim.currency(), sim.salesCount(), sim.perSale().base(),
                sim.perSale().percentPart(), sim.perSale().fixedPart(), sim.perSale().total(), sim.grossSales(),
                sim.commissionTotal(), sim.monthlyFee(), sim.platformTotal(), sim.sellerNet(), sim.effectiveRatePercent());
    }
}
