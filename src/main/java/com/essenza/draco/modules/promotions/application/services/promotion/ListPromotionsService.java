package com.essenza.draco.modules.promotions.application.services.promotion;

import java.util.List;

import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.promotions.application.input.promotion.ListPromotionsUseCase;
import com.essenza.draco.modules.promotions.domain.model.Promotion;
import com.essenza.draco.shared.security.RequestActor;

/** Promociones de la empresa con su estado al día. */
@Service
public class ListPromotionsService implements ListPromotionsUseCase {

    private final PromotionSupport support;

    public ListPromotionsService(PromotionSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PromotionDto> list() {
        RequestActor actor = support.actors.current().requireAny(PromotionSupport.VIEW, PromotionSupport.MANAGE);
        java.time.LocalDateTime now = support.now();
        return support.store.list(actor.companyId()).stream().map(p -> PromotionSupport.dto(p, now)).toList();
    }
}
