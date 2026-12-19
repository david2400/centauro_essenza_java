package com.essenza.draco.modules.catalog.application.services.attribute;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.input.attribute.DeleteProductTemplateUseCase;
import com.essenza.draco.modules.catalog.domain.model.attribute.ProductTemplate;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;

@Service
public class DeleteProductTemplateService implements DeleteProductTemplateUseCase {

    private final ProductTemplateCrudSupport support;

    public DeleteProductTemplateService(ProductTemplateCrudSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ProductTemplate current = support.templates.findById(id)
                .orElseThrow(() -> new NotFoundException("Plantilla no encontrada: " + id));
        long products = support.templates.productCounts().getOrDefault(id, 0L);
        if (products > 0) {
            throw new ConflictException("\"" + current.getName() + "\" la usan " + products
                    + (products == 1 ? " producto" : " productos") + ": cámbiales la plantilla antes de borrarla.");
        }
        support.templates.deleteById(id);
    }
}
