package com.essenza.draco.modules.sales.application.services.order;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.input.order.BulkDeleteOrdersUseCase;
import com.essenza.draco.modules.sales.application.input.order.DeleteOrderUseCase;
import com.essenza.draco.shared.common.domain.dto.BulkOperationResult;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;

/** Borrado en lote: cada orden valida las reglas del borrado individual. */
@Service
@Transactional
public class BulkDeleteOrdersService implements BulkDeleteOrdersUseCase {

    private final DeleteOrderUseCase deleteOrder;

    public BulkDeleteOrdersService(DeleteOrderUseCase deleteOrder) {
        this.deleteOrder = deleteOrder;
    }

    /** Elimina una orden validando las reglas de negocio. */
    public void deleteChecked(Long id) {
        deleteOrder.deleteById(id);
    }

    @Override
    public BulkOperationResult deleteAll(List<Long> ids) {
        List<Long> unique = ids.stream().distinct().toList();
        BulkOperationResult.Builder result = new BulkOperationResult.Builder(unique.size());
        for (Long id : unique) {
            try {
                deleteChecked(id);
                result.success();
            } catch (NotFoundException | ConflictException ex) {
                result.failure(id, ex.getMessage());
            }
        }
        return result.build();
    }
}
