package com.essenza.draco.modules.sales.application.services.dispatch;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.input.dispatch.GetDispatchPromiseUseCase;
import com.essenza.draco.modules.sales.application.output.repository.DispatchBoard.PromiseInput;
import com.essenza.draco.modules.sales.domain.model.dispatch.DispatchPromise;

@Service
public class GetDispatchPromiseService implements GetDispatchPromiseUseCase {

    private final DispatchSupport support;

    public GetDispatchPromiseService(DispatchSupport support) {
        this.support = support;
    }

    /**
     * Fija la fecha límite de una orden recién pagada (lo llama el evento de pago, sin usuario).
     *
     * @return la fecha fijada, o null si la orden no se despacha (caja) o no existe
     */
    @Override
    @Transactional(noRollbackFor = RuntimeException.class)
    public LocalDate promise(long orderId) {
        PromiseInput input = support.board.promiseInput(orderId).orElse(null);
        if (input == null) {
            return null;
        }
        LocalDate paidOn = input.paidAt() == null ? LocalDate.now(support.clock) : LocalDate.ofInstant(input.paidAt(), DispatchSupport.ZONE);
        int days = input.thirdParty() && input.offerHandlingDays() != null ? input.offerHandlingDays() : support.ownHandlingDays;
        LocalDate shipBy = DispatchPromise.shipBy(paidOn, days);
        support.board.setShipBy(orderId, shipBy);
        return shipBy;
    }
}
