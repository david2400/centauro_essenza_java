package com.essenza.draco.modules.sales.application.services.order;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.input.order.FindOrderByIdUseCase;

/** Detalle enriquecido de una orden, si existe. */
@Service
public class FindOrderByIdService implements FindOrderByIdUseCase {

    private final OrderSoporte soporte;

    public FindOrderByIdService(OrderSoporte soporte) {
        this.soporte = soporte;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrderDto> findById(Long id) {
        return soporte.find(id);
    }
}
