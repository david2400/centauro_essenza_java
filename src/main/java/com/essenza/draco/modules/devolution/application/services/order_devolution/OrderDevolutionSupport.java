package com.essenza.draco.modules.devolution.application.services.order_devolution;

import org.springframework.stereotype.Component;

import com.essenza.draco.modules.devolution.application.output.repository.OrderDevolutionRepository;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;

/** Regla compartida del borrado: solo se pueden eliminar devoluciones pendientes o rechazadas. */
@Component
public class OrderDevolutionSupport {

    private final OrderDevolutionRepository repository;

    public OrderDevolutionSupport(OrderDevolutionRepository repository) {
        this.repository = repository;
    }

    /** Elimina una devolución validando las reglas de negocio. @return true si existía y se eliminó */
    public boolean deleteChecked(Long id) {
        String state = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("No se encontró la devolución " + id + "."))
                .getState();
        if (state != null && !"P".equalsIgnoreCase(state) && !"X".equalsIgnoreCase(state)) {
            throw new ConflictException("La devolución " + id
                    + " ya está en proceso: solo se pueden eliminar devoluciones pendientes o rechazadas.");
        }
        return repository.deleteById(id);
    }
}
