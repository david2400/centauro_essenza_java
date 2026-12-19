package com.essenza.draco.modules.product_details.application.input.unit;

/** Elimina una unidad sin uso; la base no se borra mientras queden otras en su magnitud. */
public interface DeleteUnitUseCase {

    void delete(Long id);
}
