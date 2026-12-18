package com.essenza.draco.modules.devolution.application.services.order_devolution;

import com.essenza.draco.modules.devolution.application.input.flow.FindReturnableUseCase;
import com.essenza.draco.modules.devolution.application.input.flow.GetReturnUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution.CreateOrderDevolutionUseCase;
import com.essenza.draco.modules.devolution.application.dto.order_devolution.CreateOrderDevolutionDto;
import com.essenza.draco.modules.devolution.application.dto.order_devolution.OrderDevolutionDto;
import com.essenza.draco.modules.devolution.application.output.repository.MotiveDevolutionRepository;
import com.essenza.draco.modules.devolution.application.output.repository.OrderDevolutionRepository;
import com.essenza.draco.modules.devolution.domain.model.DevolutionState;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cabecera sin líneas (pendiente); preferir POST /devolution/order_devolutions/request. */
@Service
@Transactional
public class CreateOrderDevolutionService implements CreateOrderDevolutionUseCase {

    private final OrderDevolutionRepository repository;
    private final MotiveDevolutionRepository motives;
    private final FindReturnableUseCase returnable;
    private final GetReturnUseCase getReturn;

    public CreateOrderDevolutionService(OrderDevolutionRepository repository, MotiveDevolutionRepository motives,
                                        FindReturnableUseCase returnable, GetReturnUseCase getReturn) {
        this.repository = repository;
        this.motives = motives;
        this.returnable = returnable;
        this.getReturn = getReturn;
    }

    @Override
    public OrderDevolutionDto create(CreateOrderDevolutionDto input) {
        if (!returnable.forOrder(input.getOrderId(), null).returnable()) {
            throw new ConflictException("Solo se devuelven productos de órdenes pagadas, en proceso, enviadas o entregadas.");
        }
        if (motives.findById(input.getMotiveDevolutionId()).isEmpty()) {
            throw new NotFoundException("No se encontró el motivo de devolución " + input.getMotiveDevolutionId() + ".");
        }
        input.setState(DevolutionState.PENDING.code());
        input.setTotalRefundAmount(null);
        input.setApprovedBy(null);
        input.setApprovedAt(null);
        input.setReceivedBy(null);
        input.setReceivedAt(null);
        input.setInspectionNotes(null);
        OrderDevolutionDto created = repository.create(input);
        return getReturn.get(created.getId());
    }
}
