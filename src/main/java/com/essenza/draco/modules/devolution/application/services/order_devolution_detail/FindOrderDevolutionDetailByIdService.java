package com.essenza.draco.modules.devolution.application.services.order_devolution_detail;

import com.essenza.draco.modules.devolution.application.input.order_devolution_detail.FindOrderDevolutionDetailByIdUseCase;
import com.essenza.draco.modules.devolution.application.dto.order_devolution_detail.OrderDevolutionDetailDto;
import com.essenza.draco.modules.devolution.application.output.repository.OrderDevolutionDetailRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class FindOrderDevolutionDetailByIdService implements FindOrderDevolutionDetailByIdUseCase {

    private final OrderDevolutionDetailRepository repository;

    public FindOrderDevolutionDetailByIdService(OrderDevolutionDetailRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<OrderDevolutionDetailDto> findById(Long id) {
        return repository.findById(id);
    }
}
