package com.essenza.draco.modules.devolution.application.services.order_devolution_detail;

import com.essenza.draco.modules.devolution.application.input.flow.ChangeReturnLineUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution_detail.UpdateOrderDevolutionDetailUseCase;
import com.essenza.draco.modules.devolution.application.dto.order_devolution_detail.OrderDevolutionDetailDto;
import com.essenza.draco.modules.devolution.application.dto.order_devolution_detail.UpdateOrderDevolutionDetailDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cambiar una línea va por el flujo: solo mientras la devolución está pendiente. */
@Service
@Transactional
public class UpdateOrderDevolutionDetailService implements UpdateOrderDevolutionDetailUseCase {

    private final ChangeReturnLineUseCase changeLine;

    public UpdateOrderDevolutionDetailService(ChangeReturnLineUseCase changeLine) {
        this.changeLine = changeLine;
    }

    @Override
    public OrderDevolutionDetailDto update(Long id, UpdateOrderDevolutionDetailDto input) {
        return changeLine.change(id, input.getQuantity(), input.getObservation());
    }
}
