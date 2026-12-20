package com.essenza.draco.modules.sales.application.services.storefront;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.ClaimDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderMessageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderSupportDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.PanelMessageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.PanelThreadDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.SubOrderSupportDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.SupportThreadDto;
import com.essenza.draco.modules.sales.application.input.storefront.ClienteHooksUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontSupportStore;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontSupportStore.MessageRow;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontSupportStore.SubOrderRef;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontSupportStore.ThreadRow;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.modules.sales.domain.model.storefront.OrderMessageRules.Author;
import com.essenza.draco.modules.sales.domain.model.storefront.RateLimiter;
import com.essenza.draco.shared.common.marketplace.BuyerClaims;
import com.essenza.draco.shared.common.marketplace.BuyerClaims.Claim;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Lógica compartida de la ayuda con la compra: conversación del comprador por subpedido, reclamos
 * de vendedores externos y armado del hilo del panel. Sin datos de contacto en ninguna dirección.
 */
@Service
public class SupportMessageSupport {

    static final String SALES_MANAGE = "VENTAS.GESTIONAR";
    static final String SALES_VIEW = "VENTAS.VER";
    static final int PANEL_PAGE = 20;

    final StorefrontSupport storefront;
    final StorefrontSupportStore support;
    final BuyerClaims claims;
    final ClienteHooksUseCase hooks;
    final ActorProvider actors;
    final Clock clock;
    final RateLimiter messageLimiter = new RateLimiter(20, Duration.ofHours(1), 10_000);
    final RateLimiter claimLimiter = new RateLimiter(5, Duration.ofHours(1), 10_000);

    public SupportMessageSupport(StorefrontSupport storefront, StorefrontSupportStore support, BuyerClaims claims,
                                 ClienteHooksUseCase hooks, ActorProvider actors, Clock clock) {
        this.storefront = storefront;
        this.support = support;
        this.claims = claims;
        this.hooks = hooks;
        this.actors = actors;
        this.clock = clock;
    }

    long company() {
        return storefront.company();
    }

    long purchaseFor(String token, String clientKey) {
        return storefront.purchaseOf(token, storefront.company(), clientKey);
    }

    OrderSupportDto view(long company, List<SubOrderRef> orders) {
        Map<Long, List<MessageRow>> byOrder = support.messages(orders.stream().map(SubOrderRef::orderId).toList()).stream()
                .collect(Collectors.groupingBy(MessageRow::orderId));
        return new OrderSupportDto(orders.stream().map(o -> {
            Optional<Claim> claim = o.external() ? claims.latest(company, o.orderId()) : Optional.empty();
            boolean canClaim = o.external() && claims.claimable(o.state()) && claim.map(c -> !c.open()).orElse(true);
            List<OrderMessageDto> messages = byOrder.getOrDefault(o.orderId(), List.of()).stream()
                    .map(m -> new OrderMessageDto(m.id(), m.author(), m.body(), m.createdAt())).toList();
            return new SubOrderSupportDto(o.orderNumber(), messages, claim.map(c -> new ClaimDto(c.number(), c.status())).orElse(null),
                    canClaim);
        }).toList());
    }

    PanelThreadDto panelThread(long company, long orderId) {
        ThreadRow row = support.thread(company, orderId)
                .orElseThrow(() -> new NotFoundException("La orden " + orderId + " no tiene mensajes."));
        List<PanelMessageDto> messages = support.messages(List.of(orderId)).stream()
                .map(m -> new PanelMessageDto(m.id(), m.author(), m.authorName(), m.body(), m.createdAt())).toList();
        return new PanelThreadDto(summary(row), messages);
    }

    static SupportThreadDto summary(ThreadRow r) {
        return new SupportThreadDto(r.orderId(), r.orderNumber(), r.purchaseNumber(), r.sellerName(), r.customerName(), r.lastAuthor(),
                r.lastMessage(), r.lastAt(), r.messages(), Author.BUYER.name().equals(r.lastAuthor()));
    }

    static SubOrderRef pick(List<SubOrderRef> orders, String orderNumber) {
        if (orderNumber == null || orderNumber.isBlank()) {
            throw new OrderRuleViolation("Elige el envío sobre el que quieres escribir.");
        }
        String number = orderNumber.strip();
        return orders.stream().filter(o -> o.orderNumber().equalsIgnoreCase(number)).findFirst()
                .orElseThrow(() -> new NotFoundException("Ese envío no es de este pedido."));
    }

    static String key(String clientKey) {
        return clientKey == null ? "?" : clientKey;
    }
}
