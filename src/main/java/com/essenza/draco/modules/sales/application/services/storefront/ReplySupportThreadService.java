package com.essenza.draco.modules.sales.application.services.storefront;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.PanelThreadDto;
import com.essenza.draco.modules.sales.application.input.storefront.ReplySupportThreadUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontSupportStore.SubOrderRef;
import com.essenza.draco.modules.sales.domain.model.storefront.OrderMessageRules;
import com.essenza.draco.modules.sales.domain.model.storefront.OrderMessageRules.Author;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class ReplySupportThreadService implements ReplySupportThreadUseCase {

    private final SupportMessageSupport support;

    public ReplySupportThreadService(SupportMessageSupport support) {
        this.support = support;
    }

    /** Responde por la tienda (o por el vendedor) y avisa al comprador. */
    @Override
    @Transactional
    public PanelThreadDto reply(long orderId, String text) {
        RequestActor actor = support.actors.current().require(SupportMessageSupport.SALES_MANAGE);
        SubOrderRef order = support.support.subOrder(actor.companyId(), orderId)
                .orElseThrow(() -> new NotFoundException("No encontramos la orden " + orderId + "."));
        String body = OrderMessageRules.message(text);
        long id = support.support.addMessage(actor.companyId(), order.orderId(), Author.STORE.name(), actor.displayName(), body,
                support.clock.instant());
        support.hooks.orderMessage(order.orderId(), id);
        return support.panelThread(actor.companyId(), order.orderId());
    }
}
