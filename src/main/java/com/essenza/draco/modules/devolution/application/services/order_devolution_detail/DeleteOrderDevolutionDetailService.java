package com.essenza.draco.modules.devolution.application.services.order_devolution_detail;

import com.essenza.draco.modules.devolution.application.input.flow.RemoveReturnLineUseCase;
import com.essenza.draco.modules.devolution.application.input.order_devolution_detail.DeleteOrderDevolutionDetailUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Quitar una línea va por el flujo: solo mientras la devolución está pendiente. */
@Service
@Transactional
public class DeleteOrderDevolutionDetailService implements DeleteOrderDevolutionDetailUseCase {

    private final RemoveReturnLineUseCase removeLine;

    public DeleteOrderDevolutionDetailService(RemoveReturnLineUseCase removeLine) {
        this.removeLine = removeLine;
    }

    @Override
    public boolean deleteById(Long id) {
        return removeLine.remove(id);
    }
}
