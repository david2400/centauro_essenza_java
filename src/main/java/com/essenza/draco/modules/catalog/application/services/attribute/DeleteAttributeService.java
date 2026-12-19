package com.essenza.draco.modules.catalog.application.services.attribute;

import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.input.attribute.DeleteAttributeUseCase;
import com.essenza.draco.modules.catalog.domain.model.attribute.Attribute;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;

@Service
public class DeleteAttributeService implements DeleteAttributeUseCase {

    private final AttributeCrudSupport support;

    public DeleteAttributeService(AttributeCrudSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Attribute current = support.attributes.findById(id)
                .orElseThrow(() -> new NotFoundException("Atributo no encontrado: " + id));
        if (!support.attributes.inUse(Set.of(id)).isEmpty()) {
            throw new ConflictException("\"" + current.getName() + "\" se usa en plantillas o productos: quítalo de ellos antes de borrarlo.");
        }
        support.attributes.deleteById(id);
    }
}
