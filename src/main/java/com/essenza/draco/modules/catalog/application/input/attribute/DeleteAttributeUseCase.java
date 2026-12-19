package com.essenza.draco.modules.catalog.application.input.attribute;

/** Elimina un atributo que no se usa en plantillas ni productos. */
public interface DeleteAttributeUseCase {

    void delete(Long id);
}
