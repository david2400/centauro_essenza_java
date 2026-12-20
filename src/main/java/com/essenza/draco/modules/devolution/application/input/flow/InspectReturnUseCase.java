package com.essenza.draco.modules.devolution.application.input.flow;

import com.essenza.draco.modules.devolution.domain.dto.order_devolution.OrderDevolutionDto;
import com.essenza.draco.modules.devolution.domain.dto.flow.InspectReturnDto;

public interface InspectReturnUseCase {
    OrderDevolutionDto inspect(Long id, InspectReturnDto input);
}
