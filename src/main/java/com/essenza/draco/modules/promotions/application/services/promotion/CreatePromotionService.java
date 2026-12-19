package com.essenza.draco.modules.promotions.application.services.promotion;

import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionDto;
import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionInput;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.promotions.application.input.promotion.CreatePromotionUseCase;
import com.essenza.draco.modules.promotions.domain.model.Promotion;
import com.essenza.draco.shared.security.RequestActor;

/** Crea una promoción automática de la tienda. */
@Service
public class CreatePromotionService implements CreatePromotionUseCase {

    private final PromotionSupport support;

    public CreatePromotionService(PromotionSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public PromotionDto create(PromotionInput input) {
        RequestActor actor = support.actors.current().require(PromotionSupport.MANAGE);
        Promotion promotion = PromotionSupport.domain(null, input).validated();
        long id = support.store.save(actor.companyId(), promotion, actor.displayName());
        return PromotionSupport.dto(support.found(actor.companyId(), id), support.now());
    }
}
