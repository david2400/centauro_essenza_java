package com.essenza.draco.modules.promotions.application.services.promotion;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.promotions.application.input.promotion.DeletePromotionUseCase;
import com.essenza.draco.modules.promotions.domain.model.Promotion;
import com.essenza.draco.shared.security.RequestActor;

/** Elimina una promoción de la tienda. */
@Service
public class DeletePromotionService implements DeletePromotionUseCase {

    private final PromotionSupport support;

    public DeletePromotionService(PromotionSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public void delete(long id) {
        RequestActor actor = support.actors.current().require(PromotionSupport.MANAGE);
        if (!support.store.delete(actor.companyId(), id, actor.displayName())) {
            throw PromotionSupport.notFound(id);
        }
    }
}
