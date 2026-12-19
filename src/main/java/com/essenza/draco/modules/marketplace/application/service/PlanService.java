package com.essenza.draco.modules.marketplace.application.service;

import java.time.Clock;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.PlanDto;
import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.PlanEventDto;
import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.SavePlanRequest;
import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.SimulationDto;
import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.SimulationRequest;
import com.essenza.draco.modules.marketplace.application.port.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.port.PlanStore;
import com.essenza.draco.modules.marketplace.application.port.PlanStore.PlanFilter;
import com.essenza.draco.modules.marketplace.application.service.plan.CreatePlanService;
import com.essenza.draco.modules.marketplace.application.service.plan.CreatePlanVersionService;
import com.essenza.draco.modules.marketplace.application.service.plan.FindAssignablePlansService;
import com.essenza.draco.modules.marketplace.application.service.plan.GetPlanService;
import com.essenza.draco.modules.marketplace.application.service.plan.ListPlanEventsService;
import com.essenza.draco.modules.marketplace.application.service.plan.PlanSupport;
import com.essenza.draco.modules.marketplace.application.service.plan.PublishPlanService;
import com.essenza.draco.modules.marketplace.application.service.plan.RetirePlanService;
import com.essenza.draco.modules.marketplace.application.service.plan.SearchPlansService;
import com.essenza.draco.modules.marketplace.application.service.plan.SimulatePlanService;
import com.essenza.draco.modules.marketplace.application.service.plan.UpdatePlanService;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Fachada de los planes comerciales: delega cada operación en su servicio especializado. El
 * constructor crudo compone los servicios internamente para las pruebas de integración; en
 * producción Spring inyecta los servicios por operación, que llevan las anotaciones transaccionales.
 */
@Service
public class PlanService {

    private final SearchPlansService searchService;
    private final FindAssignablePlansService assignableService;
    private final GetPlanService getService;
    private final ListPlanEventsService eventsService;
    private final CreatePlanService createService;
    private final UpdatePlanService updateService;
    private final PublishPlanService publishService;
    private final CreatePlanVersionService newVersionService;
    private final RetirePlanService retireService;
    private final SimulatePlanService simulateService;

    @Autowired
    public PlanService(SearchPlansService searchService, FindAssignablePlansService assignableService,
                       GetPlanService getService, ListPlanEventsService eventsService, CreatePlanService createService,
                       UpdatePlanService updateService, PublishPlanService publishService,
                       CreatePlanVersionService newVersionService, RetirePlanService retireService,
                       SimulatePlanService simulateService) {
        this.searchService = searchService;
        this.assignableService = assignableService;
        this.getService = getService;
        this.eventsService = eventsService;
        this.createService = createService;
        this.updateService = updateService;
        this.publishService = publishService;
        this.newVersionService = newVersionService;
        this.retireService = retireService;
        this.simulateService = simulateService;
    }

    /** Constructor crudo para las pruebas de integración: compone los servicios sin transacciones. */
    public PlanService(PlanStore plans, AssignmentStore assignments, ActorProvider actors, Clock marketplaceClock) {
        PlanSupport support = new PlanSupport(plans, assignments, marketplaceClock);
        this.searchService = new SearchPlansService(support, actors);
        this.assignableService = new FindAssignablePlansService(support, actors);
        this.getService = new GetPlanService(support, actors);
        this.eventsService = new ListPlanEventsService(support, actors);
        this.createService = new CreatePlanService(support, actors, marketplaceClock);
        this.updateService = new UpdatePlanService(support, actors, marketplaceClock);
        this.publishService = new PublishPlanService(support, actors, marketplaceClock);
        this.newVersionService = new CreatePlanVersionService(support, actors, marketplaceClock);
        this.retireService = new RetirePlanService(support, actors, marketplaceClock);
        this.simulateService = new SimulatePlanService(support, actors);
    }

    public Page<PlanDto> search(PlanFilter filter, Pageable pageable) {
        return searchService.search(filter, pageable);
    }

    public List<PlanDto> assignable(String q) {
        return assignableService.assignable(q);
    }

    public PlanDto get(long id) {
        return getService.get(id);
    }

    public List<PlanEventDto> events(long id) {
        return eventsService.events(id);
    }

    public PlanDto create(SavePlanRequest request) {
        return createService.create(request);
    }

    public PlanDto update(long id, SavePlanRequest request) {
        return updateService.update(id, request);
    }

    public PlanDto publish(long id, Integer lockVersion) {
        return publishService.publish(id, lockVersion);
    }

    public PlanDto newVersion(long id, Integer lockVersion) {
        return newVersionService.newVersion(id, lockVersion);
    }

    public PlanDto retire(long id, Integer lockVersion) {
        return retireService.retire(id, lockVersion);
    }

    public SimulationDto simulate(long id, SimulationRequest request) {
        return simulateService.simulate(id, request);
    }
}
