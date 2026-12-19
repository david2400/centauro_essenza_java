package com.essenza.draco.modules.operations.application.input;

import com.essenza.draco.modules.operations.application.dto.AlertDtos.AlertsDto;

/** Centro de operaciones: las alertas de hoy, cada una solo si el usuario puede ver ese módulo. */
public interface GetOperationsAlertsUseCase {

    AlertsDto alerts();
}
