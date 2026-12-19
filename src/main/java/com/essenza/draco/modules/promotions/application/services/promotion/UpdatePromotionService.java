package com.essenza.draco.modules.promotions.application.services.promotion;

import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionDto;
import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionInput;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.promotions.application.input.promotion.UpdatePromotionUseCase;
import com.essenza.draco.modules.promotions.domain.model.Promotion;
import com.essenza.draco.shared.security.RequestActor;

/** Edita una promoción automática de la tienda. */
@Service
public class UpdatePromotionService implements UpdatePromotionUseCase {

    private final PromotionSupport support;

    public UpdatePromotionService(PromotionSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public PromotionDto update(long id, PromotionInput input) {
        RequestActor actor = support.actors.current().require(PromotionSupport.MANAGE);
        support.found(actor.companyId(), id);
        Promotion promotion = PromotionSupport.domain(id, input).validated();
        support.store.save(actor.companyId(), promotion, actor.displayName());
        return PromotionSupport.dto(support.found(actor.companyId(), id), support.now());
    }
}
