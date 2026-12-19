package com.essenza.draco.modules.product_details.application.services.unit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.product_details.application.dto.unit.UnitUsage;
import com.essenza.draco.modules.product_details.application.input.unit.DeleteUnitUseCase;
import com.essenza.draco.modules.product_details.domain.model.unit.UnitOfMeasure;
import com.essenza.draco.shared.exceptions.ConflictException;

/** Elimina una unidad sin uso; la base no se borra mientras queden otras en su magnitud. */
@Service
@Transactional
public class DeleteUnitService implements DeleteUnitUseCase {

    private final UnitSupport support;

    public DeleteUnitService(UnitSupport support) {
        this.support = support;
    }

    @Override
    public void delete(Long id) {
        UnitOfMeasure unit = support.require(id);
        UnitUsage usage = support.units.usage(id);
        if (usage.total() > 0) {
            throw new ConflictException("No se puede eliminar: la unidad se usa en " + usage.describe()
                    + ". Puedes desactivarla para que no se ofrezca más.");
        }
        if (unit.isBase() && !support.siblings(unit.getDimension(), id).isEmpty()) {
            throw new ConflictException("Es la unidad base de su magnitud: elige otra base antes de eliminarla.");
        }
        support.units.delete(id);
    }
}
