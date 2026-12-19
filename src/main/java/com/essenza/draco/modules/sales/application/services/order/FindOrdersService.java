package com.essenza.draco.modules.sales.application.services.order;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.input.order.FindOrdersUseCase;
import com.essenza.draco.modules.sales.application.output.repository.OrderRepository;

/** Todas las órdenes (listado base; el paginado va por el caso de uso de búsqueda). */
@Service
public class FindOrdersService implements FindOrdersUseCase {

    private final OrderRepository orderRepository;

    public FindOrdersService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> findAll() {
        return orderRepository.findAll();
    }
}
