package com.essenza.draco.modules.sales.application.services.storefront;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.ClaimDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderClaimRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderMessageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderMessageRequest;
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
import com.essenza.draco.modules.sales.domain.model.storefront.OrderMessageRules;
import com.essenza.draco.modules.sales.domain.model.storefront.OrderMessageRules.Author;
import com.essenza.draco.modules.sales.domain.model.storefront.RateLimiter;
import com.essenza.draco.shared.common.marketplace.BuyerClaims;
import com.essenza.draco.shared.common.marketplace.BuyerClaims.Claim;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Ayuda con la compra, como en un marketplace: el comprador escribe sobre cada subpedido desde su enlace privado y la
 * tienda responde desde el panel (por sí o por el vendedor, que aún no tiene portal); si el problema es con un vendedor
 * externo puede abrir un reclamo, que sigue el flujo de disputas. Cada respuesta de la tienda se avisa al comprador
 * (centauro_cliente). Sin datos de contacto en ninguna dirección.
 */
@Service
public class StorefrontSupportService {

    static final String SALES_MANAGE = "VENTAS.GESTIONAR";
    static final String SALES_VIEW = "VENTAS.VER";
    static final int PANEL_PAGE = 20;

    private final StorefrontService store;
    private final StorefrontSupportStore support;
    private final BuyerClaims claims;
    private final ClienteHooksUseCase hooks;
    private final ActorProvider actors;
    private final Clock clock;
    private final RateLimiter messageLimiter = new RateLimiter(20, Duration.ofHours(1), 10_000);
    private final RateLimiter claimLimiter = new RateLimiter(5, Duration.ofHours(1), 10_000);

    @Autowired
    public StorefrontSupportService(StorefrontService store, StorefrontSupportStore support, BuyerClaims claims,
                                    ClienteHooksUseCase hooks, ActorProvider actors) {
        this(store, support, claims, hooks, actors, Clock.systemUTC());
    }

    StorefrontSupportService(StorefrontService store, StorefrontSupportStore support, BuyerClaims claims, ClienteHooksUseCase hooks,
                             ActorProvider actors, Clock clock) {
        this.store = store;
        this.support = support;
        this.claims = claims;
        this.hooks = hooks;
        this.actors = actors;
        this.clock = clock;
    }

    // ── Comprador (enlace privado) ─────────────────────────────────────────

    @Transactional(readOnly = true)
    public OrderSupportDto view(String token, String clientKey) {
        long company = store.storeCompany();
        return view(company, support.subOrders(store.purchaseFor(token, clientKey)));
    }

    @Transactional
    public OrderSupportDto message(String token, OrderMessageRequest request, String clientKey) {
        long company = store.storeCompany();
        List<SubOrderRef> orders = support.subOrders(store.purchaseFor(token, clientKey));
        SubOrderRef order = pick(orders, request == null ? null : request.orderNumber());
        String body = OrderMessageRules.message(request.message());
        if (!messageLimiter.tryAcquire(key(clientKey), clock.instant())) {
            throw new ConflictException("Enviaste muchos mensajes seguidos. Inténtalo más tarde.");
        }
        if (support.countMessages(order.orderId()) >= OrderMessageRules.MAX_PER_ORDER) {
            throw new ConflictException("Esta conversación llegó a su límite. Escríbenos por PQRS para seguir.");
        }
        support.addMessage(company, order.orderId(), Author.BUYER.name(), null, body, clock.instant());
        return view(company, orders);
    }

    @Transactional
    public OrderSupportDto claim(String token, OrderClaimRequest request, String clientKey) {
        long company = store.storeCompany();
        List<SubOrderRef> orders = support.subOrders(store.purchaseFor(token, clientKey));
        SubOrderRef order = pick(orders, request == null ? null : request.orderNumber());
        if (!order.external()) {
            throw new OrderRuleViolation("Lo que vendió la tienda se atiende con una devolución o una PQRS.");
        }
        if (!claimLimiter.tryAcquire(key(clientKey), clock.instant())) {
            throw new ConflictException("Abriste muchos reclamos seguidos. Inténtalo más tarde.");
        }
        claims.open(company, order.orderId(), request.reason(), request.description());
        return view(company, orders);
    }

    // ── Panel ─────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public PageDto<SupportThreadDto> inbox(boolean awaiting, int page) {
        RequestActor actor = actors.current().requireAny(SALES_VIEW, SALES_MANAGE);
        int p = Math.max(0, Math.min(page, 500));
        var found = support.threads(actor.companyId(), awaiting, p * PANEL_PAGE, PANEL_PAGE);
        return new PageDto<>(found.rows().stream().map(StorefrontSupportService::summary).toList(), p, PANEL_PAGE, found.total());
    }

    @Transactional(readOnly = true)
    public PanelThreadDto thread(long orderId) {
        RequestActor actor = actors.current().requireAny(SALES_VIEW, SALES_MANAGE);
        return panelThread(actor.companyId(), orderId);
    }

    /** Responde por la tienda (o por el vendedor) y avisa al comprador. */
    @Transactional
    public PanelThreadDto reply(long orderId, String text) {
        RequestActor actor = actors.current().require(SALES_MANAGE);
        SubOrderRef order = support.subOrder(actor.companyId(), orderId)
                .orElseThrow(() -> new NotFoundException("No encontramos la orden " + orderId + "."));
        String body = OrderMessageRules.message(text);
        long id = support.addMessage(actor.companyId(), order.orderId(), Author.STORE.name(), actor.displayName(), body, clock.instant());
        hooks.orderMessage(order.orderId(), id);
        return panelThread(actor.companyId(), order.orderId());
    }

    // ── Apoyo ─────────────────────────────────────────────────────────────

    private OrderSupportDto view(long company, List<SubOrderRef> orders) {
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

    private PanelThreadDto panelThread(long company, long orderId) {
        ThreadRow row = support.thread(company, orderId)
                .orElseThrow(() -> new NotFoundException("La orden " + orderId + " no tiene mensajes."));
        List<PanelMessageDto> messages = support.messages(List.of(orderId)).stream()
                .map(m -> new PanelMessageDto(m.id(), m.author(), m.authorName(), m.body(), m.createdAt())).toList();
        return new PanelThreadDto(summary(row), messages);
    }

    private static SupportThreadDto summary(ThreadRow r) {
        return new SupportThreadDto(r.orderId(), r.orderNumber(), r.purchaseNumber(), r.sellerName(), r.customerName(), r.lastAuthor(),
                r.lastMessage(), r.lastAt(), r.messages(), Author.BUYER.name().equals(r.lastAuthor()));
    }

    private static SubOrderRef pick(List<SubOrderRef> orders, String orderNumber) {
        if (orderNumber == null || orderNumber.isBlank()) {
            throw new OrderRuleViolation("Elige el envío sobre el que quieres escribir.");
        }
        String number = orderNumber.strip();
        return orders.stream().filter(o -> o.orderNumber().equalsIgnoreCase(number)).findFirst()
                .orElseThrow(() -> new NotFoundException("Ese envío no es de este pedido."));
    }

    private static String key(String clientKey) {
        return clientKey == null ? "?" : clientKey;
    }
}
