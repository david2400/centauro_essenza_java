package com.essenza.draco.modules.sales.application.services.product_order;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.product_order.ProductOrderDto;
import com.essenza.draco.modules.sales.application.input.product_order.FindProductOrdersUseCase;
import com.essenza.draco.modules.sales.application.output.repository.ProductOrderRepository;

/** Líneas de la orden, filtradas por la orden padre. */
@Service
public class FindProductOrdersService implements FindProductOrdersUseCase {

    private final ProductOrderRepository productOrderRepository;

    public FindProductOrdersService(ProductOrderRepository productOrderRepository) {
        this.productOrderRepository = productOrderRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductOrderDto> findAll() {
        return productOrderRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductOrderDto> findByOrderId(Long orderId) {
        return productOrderRepository.findByOrderId(orderId);
    }
}
