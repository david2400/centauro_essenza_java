package com.essenza.draco.modules.marketplace.application.input.consignment;

import java.time.LocalDate;

/** Unidades-día en consignación de un vendedor en el rango (para el cargo de almacenamiento). */
public interface CalculateConsignmentUnitDaysUseCase {

    long unitDays(long companyId, long sellerId, LocalDate from, LocalDate to);
}
