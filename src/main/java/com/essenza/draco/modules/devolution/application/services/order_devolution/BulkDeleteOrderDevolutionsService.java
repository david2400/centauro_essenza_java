package com.essenza.draco.modules.devolution.application.services.order_devolution;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.devolution.application.input.order_devolution.BulkDeleteOrderDevolutionsUseCase;
import com.essenza.draco.shared.common.domain.dto.BulkOperationResult;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;

/** Eliminación en lote; cada id se valida por separado. */
@Service
@Transactional
public class BulkDeleteOrderDevolutionsService implements BulkDeleteOrderDevolutionsUseCase {

    private final OrderDevolutionSupport support;

    public BulkDeleteOrderDevolutionsService(OrderDevolutionSupport support) {
        this.support = support;
    }

    @Override
    public BulkOperationResult deleteAll(List<Long> ids) {
        List<Long> unique = ids.stream().distinct().toList();
        BulkOperationResult.Builder result = new BulkOperationResult.Builder(unique.size());
        for (Long id : unique) {
            try {
                support.deleteChecked(id);
                result.success();
            } catch (NotFoundException | ConflictException ex) {
                result.failure(id, ex.getMessage());
            }
        }
        return result.build();
    }
}
