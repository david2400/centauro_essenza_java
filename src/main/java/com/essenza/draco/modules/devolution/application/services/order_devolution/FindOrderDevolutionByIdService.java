package com.essenza.draco.modules.devolution.application.services.order_devolution;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.devolution.application.input.flow.GetReturnUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution.FindOrderDevolutionByIdUseCase;
import com.essenza.draco.modules.devolution.application.dto.order_devolution.OrderDevolutionDto;
import com.essenza.draco.modules.devolution.application.output.repository.OrderDevolutionRepository;

@Service
@Transactional(readOnly = true)
public class FindOrderDevolutionByIdService implements FindOrderDevolutionByIdUseCase {

    private final OrderDevolutionRepository repository;
    private final GetReturnUseCase getReturn;

    public FindOrderDevolutionByIdService(OrderDevolutionRepository repository, GetReturnUseCase getReturn) {
        this.repository = repository;
        this.getReturn = getReturn;
    }

    @Override
    public Optional<OrderDevolutionDto> findById(Long id) {
        if (repository.findById(id).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(getReturn.get(id));
    }
}
