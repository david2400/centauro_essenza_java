package com.essenza.draco.modules.marketplace.application.services.consignment;

import com.essenza.draco.modules.marketplace.application.input.consignment.CalculateConsignmentUnitDaysUseCase;
import java.time.Clock;
import java.time.Instant;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore;

/**
 * Unidades-día del vendedor en el período (cierre de cada día en la zona del marketplace).
 * Lo usa la generación de cargos del ciclo, con su propio permiso.
 */
@Service
public class CalculateConsignmentUnitDaysService implements CalculateConsignmentUnitDaysUseCase {

    private final ConsignmentSupport support;
    private final Clock clock;

    public CalculateConsignmentUnitDaysService(ConsignmentSupport support, Clock marketplaceClock) {
        this.support = support;
        this.clock = marketplaceClock;
    }

    @Transactional(readOnly = true)
    public long unitDays(long companyId, long sellerId, java.time.LocalDate from, java.time.LocalDate to) {
        java.time.ZoneId zone = clock.getZone();
        Instant start = from.atStartOfDay(zone).toInstant();
        Instant end = to.plusDays(1).atStartOfDay(zone).toInstant();
        Map<java.time.LocalDate, Integer> byDay = new java.util.HashMap<>();
        for (ConsignmentStore.Delta delta : support.store.deltas(companyId, sellerId, start, end)) {
            byDay.merge(java.time.LocalDate.ofInstant(delta.at(), zone), delta.quantity(), Integer::sum);
        }
        return com.essenza.draco.modules.marketplace.domain.consignment.StorageCharge.unitDays(
                support.store.unitsBefore(companyId, sellerId, start), byDay, from, to);
    }
}
