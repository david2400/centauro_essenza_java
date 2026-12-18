package com.essenza.draco.modules.devolution.application.services.order_devolution;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.devolution.application.input.order_devolution.FindOrderDevolutionsUseCase;
import com.essenza.draco.modules.devolution.application.dto.order_devolution.OrderDevolutionDto;
import com.essenza.draco.modules.devolution.application.output.repository.OrderDevolutionRepository;

@Service
@Transactional(readOnly = true)
public class FindOrderDevolutionsService implements FindOrderDevolutionsUseCase {

    private final OrderDevolutionRepository repository;

    public FindOrderDevolutionsService(OrderDevolutionRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<OrderDevolutionDto> findAll() {
        return repository.findAll();
    }
}
