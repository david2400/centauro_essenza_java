package com.essenza.draco.modules.marketplace.application.input.assignment;

/** Cancela un cambio de plan programado que no ha empezado. Motivo obligatorio. */
public interface CancelPlanAssignmentUseCase {

    void cancel(long sellerId, long assignmentId, String reason);
}
