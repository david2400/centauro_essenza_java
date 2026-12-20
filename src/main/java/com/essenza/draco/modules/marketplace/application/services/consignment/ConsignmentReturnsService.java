package com.essenza.draco.modules.marketplace.application.services.consignment;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.essenza.draco.modules.marketplace.application.input.consignment.ReceiveConsignmentReturnUseCase;
import com.essenza.draco.shared.common.marketplace.ConsignmentReturns;

/** Adaptador del contrato con devoluciones: reingreso a consignación de lo devuelto por el comprador. */
@Component
public class ConsignmentReturnsService implements ConsignmentReturns {

    private final ReceiveConsignmentReturnUseCase receiveReturn;

    public ConsignmentReturnsService(ReceiveConsignmentReturnUseCase receiveReturn) {
        this.receiveReturn = receiveReturn;
    }

    @Override
    public Set<Long> receiveReturn(Long orderId, Long returnCaseId, Long warehouseId, List<ReturnedLine> lines) {
        return receiveReturn.receiveReturn(orderId, returnCaseId, warehouseId, lines);
    }
}
