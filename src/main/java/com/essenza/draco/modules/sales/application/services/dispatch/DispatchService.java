package com.essenza.draco.modules.sales.application.services.dispatch;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.dispatch.DispatchDtos.BackfillResultDto;
import com.essenza.draco.modules.sales.application.dto.dispatch.DispatchDtos.DispatchRowDto;
import com.essenza.draco.modules.sales.application.dto.dispatch.DispatchDtos.DispatchStatsDto;
import com.essenza.draco.modules.sales.application.input.dispatch.BackfillDispatchPromisesUseCase;
import com.essenza.draco.modules.sales.application.input.dispatch.GetDispatchPromiseUseCase;
import com.essenza.draco.modules.sales.application.input.dispatch.GetDispatchStatsUseCase;
import com.essenza.draco.modules.sales.application.input.dispatch.SearchDispatchesUseCase;
import com.essenza.draco.modules.sales.application.output.repository.DispatchBoard;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Fachada delegante de despachos: la lógica vive en los servicios por operación de este paquete
 * (las anotaciones transaccionales aplican ahí). Los constructores crudos existen para las pruebas
 * de integración que arman el servicio a mano; en producción Spring usa el constructor con los
 * servicios por operación.
 */
@Service
public class DispatchService {

    private final GetDispatchPromiseUseCase promise;
    private final SearchDispatchesUseCase searchDispatches;
    private final GetDispatchStatsUseCase stats;
    private final BackfillDispatchPromisesUseCase backfill;

    @Autowired
    public DispatchService(GetDispatchPromiseUseCase promise, SearchDispatchesUseCase searchDispatches,
                           GetDispatchStatsUseCase stats, BackfillDispatchPromisesUseCase backfill) {
        this.promise = promise;
        this.searchDispatches = searchDispatches;
        this.stats = stats;
        this.backfill = backfill;
    }

    /** Constructor crudo para las pruebas de integración que arman el servicio a mano. */
    public DispatchService(DispatchBoard board, ActorProvider actors, int ownHandlingDays, Clock clock) {
        DispatchSupport support = new DispatchSupport(board, actors, ownHandlingDays, clock);
        this.promise = new GetDispatchPromiseService(support);
        this.searchDispatches = new SearchDispatchesService(support);
        this.stats = new GetDispatchStatsService(support);
        this.backfill = new BackfillDispatchPromisesService(support, this.promise);
    }

    /** Constructor crudo con el reloj del sistema. */
    public DispatchService(DispatchBoard board, ActorProvider actors,
                           @Value("${essenza.orders.handling-days:1}") int ownHandlingDays) {
        this(board, actors, ownHandlingDays, Clock.system(DispatchSupport.ZONE));
    }

    public LocalDate promise(long orderId) {
        return promise.promise(orderId);
    }

    public Page<DispatchRowDto> search(String view, String seller, String q, Pageable pageable) {
        return searchDispatches.search(view, seller, q, pageable);
    }

    public DispatchStatsDto stats() {
        return stats.stats();
    }

    public BackfillResultDto backfill() {
        return backfill.backfill();
    }
}
