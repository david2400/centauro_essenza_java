package com.essenza.draco.modules.sales.application.services.product_order;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.product_order.ProductOrderDto;
import com.essenza.draco.modules.sales.application.input.product_order.FindProductOrderByIdUseCase;
import com.essenza.draco.modules.sales.application.output.repository.ProductOrderRepository;

/** Detalle de una línea de orden. */
@Service
public class FindProductOrderByIdService implements FindProductOrderByIdUseCase {

    private final ProductOrderRepository productOrderRepository;

    public FindProductOrderByIdService(ProductOrderRepository productOrderRepository) {
        this.productOrderRepository = productOrderRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductOrderDto> findById(Long id) {
        return productOrderRepository.findById(id);
    }
}
