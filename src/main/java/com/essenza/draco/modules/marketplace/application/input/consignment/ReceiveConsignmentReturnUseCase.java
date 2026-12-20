package com.essenza.draco.modules.marketplace.application.input.consignment;

import java.util.List;
import java.util.Set;

import com.essenza.draco.shared.common.marketplace.ConsignmentReturns.ReturnedLine;

/** Reingresa a consignación las líneas devueltas por el comprador, exigiendo bodega de reingreso. */
public interface ReceiveConsignmentReturnUseCase {

    Set<Long> receiveReturn(Long orderId, Long returnCaseId, Long warehouseId, List<ReturnedLine> lines);
}
