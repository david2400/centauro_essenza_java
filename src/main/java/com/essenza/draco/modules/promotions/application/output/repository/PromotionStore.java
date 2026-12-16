package com.essenza.draco.modules.promotions.application.output.repository;

import java.util.List;
import java.util.Optional;

import com.essenza.draco.modules.promotions.domain.model.Promotion;

/** Promociones de una empresa para el panel (sin las borradas). */
public interface PromotionStore {

    /** Tope de promociones listadas. */
    int MAX_LIST = 500;

    /** Las más recientes primero. */
    List<Promotion> list(long companyId);

    Optional<Promotion> find(long companyId, long id);

    /** Crea ({@code id} vacío) o reemplaza una promoción ya validada; devuelve su id. */
    long save(long companyId, Promotion promotion, String actor);

    /** Borrado lógico; false si no existe en la empresa. */
    boolean delete(long companyId, long id, String actor);
}
