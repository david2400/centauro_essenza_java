package com.essenza.draco.modules.devolution.application.input.flow;

import com.essenza.draco.modules.devolution.domain.dto.order_devolution.OrderDevolutionDto;

public interface GetReturnUseCase {
    OrderDevolutionDto get(Long id);
}
