package com.essenza.draco.modules.catalog.application.input.attribute;

/** Elimina una plantilla que ningún producto usa. */
public interface DeleteProductTemplateUseCase {

    void delete(Long id);
}
