package com.essenza.draco.modules.promotions.application.services.promotion;

import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.promotions.application.input.promotion.GetPromotionUseCase;
import com.essenza.draco.modules.promotions.domain.model.Promotion;
import com.essenza.draco.shared.security.RequestActor;

/** Detalle de una promoción con su estado al día. */
@Service
public class GetPromotionService implements GetPromotionUseCase {

    private final PromotionSupport support;

    public GetPromotionService(PromotionSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public PromotionDto get(long id) {
        RequestActor actor = support.actors.current().requireAny(PromotionSupport.VIEW, PromotionSupport.MANAGE);
        return PromotionSupport.dto(support.found(actor.companyId(), id), support.now());
    }
}
