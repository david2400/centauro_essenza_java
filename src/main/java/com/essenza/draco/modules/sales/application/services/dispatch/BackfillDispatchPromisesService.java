package com.essenza.draco.modules.sales.application.services.dispatch;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.dispatch.DispatchDtos.BackfillResultDto;
import com.essenza.draco.modules.sales.application.input.dispatch.BackfillDispatchPromisesUseCase;
import com.essenza.draco.modules.sales.application.input.dispatch.GetDispatchPromiseUseCase;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class BackfillDispatchPromisesService implements BackfillDispatchPromisesUseCase {

    private final DispatchSupport support;
    private final GetDispatchPromiseUseCase promise;

    public BackfillDispatchPromisesService(DispatchSupport support, GetDispatchPromiseUseCase promise) {
        this.support = support;
        this.promise = promise;
    }

    /** Calcula la fecha límite de las órdenes abiertas pagadas antes de esta función (idempotente). */
    @Override
    @Transactional
    public BackfillResultDto backfill() {
        RequestActor actor = support.actors.current().require("VENTAS.GESTIONAR");
        int updated = 0;
        for (Long id : support.board.openWithoutShipBy(actor.companyId(), DispatchSupport.BACKFILL_LIMIT)) {
            if (promise.promise(id) != null) {
                updated++;
            }
        }
        return new BackfillResultDto(updated);
    }
}
