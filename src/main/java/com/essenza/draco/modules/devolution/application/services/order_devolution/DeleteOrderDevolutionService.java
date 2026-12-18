package com.essenza.draco.modules.devolution.application.services.order_devolution;

import com.essenza.draco.modules.devolution.application.input.order_devolution.DeleteOrderDevolutionUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Solo se pueden eliminar devoluciones pendientes o rechazadas. */
@Service
@Transactional
public class DeleteOrderDevolutionService implements DeleteOrderDevolutionUseCase {

    private final OrderDevolutionSupport support;

    public DeleteOrderDevolutionService(OrderDevolutionSupport support) {
        this.support = support;
    }

    @Override
    public boolean deleteById(Long id) {
        return support.deleteChecked(id);
    }
}
