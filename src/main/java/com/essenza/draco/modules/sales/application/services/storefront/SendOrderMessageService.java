package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderMessageRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderSupportDto;
import com.essenza.draco.modules.sales.application.input.storefront.SendOrderMessageUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontSupportStore.SubOrderRef;
import com.essenza.draco.modules.sales.domain.model.storefront.OrderMessageRules;
import com.essenza.draco.modules.sales.domain.model.storefront.OrderMessageRules.Author;
import com.essenza.draco.shared.exceptions.ConflictException;

@Service
public class SendOrderMessageService implements SendOrderMessageUseCase {

    private final SupportMessageSupport support;

    public SendOrderMessageService(SupportMessageSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public OrderSupportDto message(String token, OrderMessageRequest request, String clientKey) {
        long company = support.store.storeCompany();
        List<SubOrderRef> orders = support.support.subOrders(support.store.purchaseFor(token, clientKey));
        SubOrderRef order = SupportMessageSupport.pick(orders, request == null ? null : request.orderNumber());
        String body = OrderMessageRules.message(request.message());
        if (!support.messageLimiter.tryAcquire(SupportMessageSupport.key(clientKey), support.clock.instant())) {
            throw new ConflictException("Enviaste muchos mensajes seguidos. Inténtalo más tarde.");
        }
        if (support.support.countMessages(order.orderId()) >= OrderMessageRules.MAX_PER_ORDER) {
            throw new ConflictException("Esta conversación llegó a su límite. Escríbenos por PQRS para seguir.");
        }
        support.support.addMessage(company, order.orderId(), Author.BUYER.name(), null, body, support.clock.instant());
        return support.view(company, orders);
    }
}
