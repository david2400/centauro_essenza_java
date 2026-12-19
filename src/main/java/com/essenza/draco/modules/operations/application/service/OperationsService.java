package com.essenza.draco.modules.operations.application.service;

import java.time.Clock;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.operations.application.dto.AlertDtos.AlertsDto;
import com.essenza.draco.modules.operations.application.port.OperationsReadModel;
import com.essenza.draco.modules.operations.application.service.alerts.GetOperationsAlertsService;
import com.essenza.draco.modules.operations.domain.AlertCatalog.Thresholds;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Fachada del centro de operaciones: delega en el servicio especializado. El constructor crudo
 * compone el servicio internamente para las pruebas de integración.
 */
@Service
public class OperationsService {

    private final GetOperationsAlertsService alertsService;

    @Autowired
    public OperationsService(GetOperationsAlertsService alertsService) {
        this.alertsService = alertsService;
    }

    /** Constructor crudo para las pruebas de integración: umbrales y reloj fijos. */
    public OperationsService(OperationsReadModel readModel, ActorProvider actors, Thresholds thresholds, Clock clock) {
        this.alertsService = new GetOperationsAlertsService(readModel, actors, thresholds, clock);
    }

    public AlertsDto alerts() {
        return alertsService.alerts();
    }
}
