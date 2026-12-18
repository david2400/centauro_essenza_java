package com.essenza.draco.modules.devolution.application.services.order_devolution_detail;

import com.essenza.draco.modules.devolution.application.input.order_devolution_detail.FindOrderDevolutionDetailsUseCase;
import com.essenza.draco.modules.devolution.application.dto.order_devolution_detail.OrderDevolutionDetailDto;
import com.essenza.draco.modules.devolution.application.output.repository.OrderDevolutionDetailRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class FindOrderDevolutionDetailsService implements FindOrderDevolutionDetailsUseCase {

    private final OrderDevolutionDetailRepository repository;

    public FindOrderDevolutionDetailsService(OrderDevolutionDetailRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<OrderDevolutionDetailDto> findAll() {
        return repository.findAll();
    }
}
