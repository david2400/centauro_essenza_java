package com.essenza.draco.modules.devolution.application.services.order_devolution;

import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.devolution.application.input.flow.EditReturnUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution.UpdateOrderDevolutionUseCase;
import com.essenza.draco.modules.devolution.application.dto.order_devolution.OrderDevolutionDto;
import com.essenza.draco.modules.devolution.application.dto.order_devolution.UpdateOrderDevolutionDto;
import com.essenza.draco.modules.devolution.application.output.repository.OrderDevolutionRepository;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;

/**
 * Solo datos generales. Los cambios de estado van por las acciones del flujo
 * (aprobar, recibir, inspeccionar, reembolsar, rechazar); la orden no se puede cambiar.
 */
@Service
@Transactional
public class UpdateOrderDevolutionService implements UpdateOrderDevolutionUseCase {

    private final OrderDevolutionRepository repository;
    private final EditReturnUseCase editReturn;

    public UpdateOrderDevolutionService(OrderDevolutionRepository repository, EditReturnUseCase editReturn) {
        this.repository = repository;
        this.editReturn = editReturn;
    }

    @Override
    public OrderDevolutionDto update(Long id, UpdateOrderDevolutionDto input) {
        OrderDevolutionDto current = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("No se encontró la devolución " + id + "."));
        if (input.getState() != null && !input.getState().isBlank()
                && !input.getState().trim().equalsIgnoreCase(current.getState())) {
            throw new ConflictException("El estado de la devolución cambia con sus acciones (aprobar, recibir, inspeccionar, "
                    + "reembolsar o rechazar), no editándola.");
        }
        if (input.getOrderId() != null && !Objects.equals(input.getOrderId(), current.getOrderId())) {
            throw new ConflictException("No se puede cambiar la orden de una devolución.");
        }
        return editReturn.edit(id, input.getMotiveDevolutionId(), input.getObservation(), input.getReturnMethodId(),
                input.getRefundMethodId(), input.getExternalReference());
    }
}
