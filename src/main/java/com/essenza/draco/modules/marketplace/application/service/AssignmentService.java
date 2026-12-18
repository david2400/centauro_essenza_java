package com.essenza.draco.modules.marketplace.application.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.AssignPlanRequest;
import com.essenza.draco.modules.marketplace.application.dto.PlanDtos.AssignmentDto;
import com.essenza.draco.modules.marketplace.application.port.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.port.AssignmentStore.AssignmentRow;
import com.essenza.draco.modules.marketplace.application.port.PlanStore;
import com.essenza.draco.modules.marketplace.application.port.SellerStore;
import com.essenza.draco.modules.marketplace.application.service.assignment.AssignPlanService;
import com.essenza.draco.modules.marketplace.application.service.assignment.AssignmentSupport;
import com.essenza.draco.modules.marketplace.application.service.assignment.CancelPlanAssignmentService;
import com.essenza.draco.modules.marketplace.application.service.assignment.ListSellerAssignmentsService;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Asignación de planes a vendedores externos.
 *
 * <p>Fachada de compatibilidad para las pruebas de integración: compone los servicios por
 * operación de {@code service.assignment}. En producción los controladores usan las interfaces
 * de {@code input.assignment}.</p>
 */
public class AssignmentService {

    private final ListSellerAssignmentsService listService;
    private final AssignPlanService assignService;
    private final CancelPlanAssignmentService cancelService;

    public AssignmentService(SellerStore sellers, PlanStore plans, AssignmentStore assignments, ActorProvider actors,
                             Clock marketplaceClock) {
        AssignmentSupport support = new AssignmentSupport(sellers, marketplaceClock);
        this.listService = new ListSellerAssignmentsService(assignments, actors, support);
        this.assignService = new AssignPlanService(sellers, plans, assignments, actors, support);
        this.cancelService = new CancelPlanAssignmentService(sellers, assignments, actors, support);
    }

    public List<AssignmentDto> list(long sellerId) {
        return listService.list(sellerId);
    }

    public AssignmentDto assign(long sellerId, AssignPlanRequest request) {
        return assignService.assign(sellerId, request);
    }

    /** Cancela un cambio programado; el plan vigente vuelve a quedar sin fecha de fin. */
    public void cancel(long sellerId, long assignmentId, String reason) {
        cancelService.cancel(sellerId, assignmentId, reason);
    }

    public static AssignmentDto toDto(AssignmentRow a, LocalDate today) {
        return AssignmentSupport.toDto(a, today);
    }
}
