package com.essenza.draco.modules.shipping_logistics.dispatch.application.services.dispatch_product;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.input.dispatch_product.BulkDeleteDispatchProductsUseCase;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.output.repository.DispatchProductRepository;
import com.essenza.draco.shared.common.domain.dto.BulkOperationResult;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;

/** Borrado en lote de despachos: cada uno valida que exista. */
@Service
@Transactional
public class BulkDeleteDispatchProductsService implements BulkDeleteDispatchProductsUseCase {

    private final DispatchProductRepository repository;

    public BulkDeleteDispatchProductsService(DispatchProductRepository repository) {
        this.repository = repository;
    }

    /** Elimina un despacho validando las reglas de negocio. */
    public void deleteChecked(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new NotFoundException("No se encontró el despacho " + id + ".");
        }
        repository.deleteById(id);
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
