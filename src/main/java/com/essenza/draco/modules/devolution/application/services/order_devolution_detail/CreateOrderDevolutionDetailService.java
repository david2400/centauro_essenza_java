package com.essenza.draco.modules.devolution.application.services.order_devolution_detail;

import com.essenza.draco.modules.devolution.application.input.flow.AddReturnLineUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution_detail.CreateOrderDevolutionDetailUseCase;
import com.essenza.draco.modules.devolution.application.dto.order_devolution_detail.CreateOrderDevolutionDetailDto;
import com.essenza.draco.modules.devolution.application.dto.order_devolution_detail.OrderDevolutionDetailDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Agregar una línea va por el flujo: solo mientras está pendiente, con precio, SKU y nombre de la línea de la orden. */
@Service
@Transactional
public class CreateOrderDevolutionDetailService implements CreateOrderDevolutionDetailUseCase {

    private final AddReturnLineUseCase addLine;

    public CreateOrderDevolutionDetailService(AddReturnLineUseCase addLine) {
        this.addLine = addLine;
    }

    @Override
    public OrderDevolutionDetailDto create(CreateOrderDevolutionDetailDto input) {
        return addLine.add(input.getOrderDevolutionId(), input.getProductOrderId(), input.getQuantity(), input.getObservation());
    }
}
