package com.essenza.draco.modules.sales.application.storefront;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderClaimRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderMessageRequest;
import com.essenza.draco.modules.sales.application.input.storefront.ClienteHooksUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontSupportStore;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontSupportStore.MessageRow;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontSupportStore.SubOrderRef;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontSupportStore.ThreadRow;
import com.essenza.draco.modules.sales.application.services.storefront.OpenOrderClaimService;
import com.essenza.draco.modules.sales.application.services.storefront.ReplySupportThreadService;
import com.essenza.draco.modules.sales.application.services.storefront.SendOrderMessageService;
import com.essenza.draco.modules.sales.application.services.storefront.StorefrontSupport;
import com.essenza.draco.modules.sales.application.services.storefront.SupportMessageSupport;
import com.essenza.draco.modules.sales.application.services.storefront.ViewOrderSupportService;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.shared.common.marketplace.BuyerClaims;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

class StorefrontSupportServiceTest {

    static final long COMPANY = 7;
    static final Instant AT = Instant.parse("2026-11-27T15:00:00Z");
    StorefrontSupport storefront = mock(StorefrontSupport.class);
    StorefrontSupportStore support = mock(StorefrontSupportStore.class);
    BuyerClaims claims = mock(BuyerClaims.class);
    ClienteHooksUseCase hooks = mock(ClienteHooksUseCase.class);
    ActorProvider actors = mock(ActorProvider.class);
    SupportMessageSupport messageSupport = new SupportMessageSupport(storefront, support, claims, hooks, actors, java.time.Clock.systemUTC());
    Threads service = new Threads(messageSupport);

    @BeforeEach
    void setUp() {
        when(storefront.company()).thenReturn(COMPANY);
        when(storefront.purchaseOf("tok", COMPANY, "1.1.1.1")).thenReturn(40L);
        when(support.subOrders(40)).thenReturn(List.of(new SubOrderRef(1, "ORD-1", "DELIVERED", false),
                new SubOrderRef(2, "ORD-2", "SHIPPED", true)));
        when(claims.claimable("SHIPPED")).thenReturn(true);
        when(claims.latest(COMPANY, 2)).thenReturn(Optional.empty());
    }

    @Test
    void buyerSeesMessagesAndWhereItCanClaim() {
        when(support.messages(List.of(1L, 2L))).thenReturn(List.of(new MessageRow(5, 2, "STORE", "Ana", "Ya va en camino", AT)));
        var view = service.view("tok", "1.1.1.1");
        assertThat(view.subOrders()).hasSize(2);
        assertThat(view.subOrders().get(0).canClaim()).isFalse();
        assertThat(view.subOrders().get(1).canClaim()).isTrue();
        assertThat(view.subOrders().get(1).messages()).singleElement().satisfies(m -> assertThat(m.author()).isEqualTo("STORE"));
        when(claims.latest(COMPANY, 2)).thenReturn(Optional.of(new BuyerClaims.Claim("DSP-000001", "OPEN")));
        assertThat(service.view("tok", "1.1.1.1").subOrders().get(1).canClaim()).isFalse();
    }

    @Test
    void buyerWritesOnlyAboutItsOwnSubOrders() {
        service.message("tok", new OrderMessageRequest("ord-2", "  ¿Cuándo llega?  "), "1.1.1.1");
        verify(support).addMessage(eq(COMPANY), eq(2L), eq("BUYER"), isNull(), eq("¿Cuándo llega?"), any());
        assertThatThrownBy(() -> service.message("tok", new OrderMessageRequest("ORD-9", "Hola"), "1.1.1.1"))
                .isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> service.message("tok", new OrderMessageRequest("ORD-2", "mi whatsapp"), "1.1.1.1"))
                .isInstanceOf(OrderRuleViolation.class);
        verify(hooks, never()).orderMessage(anyLong(), anyLong());
    }

    @Test
    void claimsOnlyAgainstExternalSellers() {
        assertThatThrownBy(() -> service.claim("tok", new OrderClaimRequest("ORD-1", "DEFECTIVE", "Llegó roto el producto"), "1.1.1.1"))
                .isInstanceOf(OrderRuleViolation.class);
        service.claim("tok", new OrderClaimRequest("ORD-2", "DEFECTIVE", "Llegó roto el producto"), "1.1.1.1");
        verify(claims).open(COMPANY, 2, "DEFECTIVE", "Llegó roto el producto");
    }

    @Test
    void storeRepliesNotifyTheBuyerAndNeedPermission() {
        when(actors.current()).thenReturn(new RequestActor(COMPANY, "u1", "Ana", Set.of("VENTAS.VER")));
        assertThatThrownBy(() -> service.reply(2, "Ya va en camino")).hasMessageContaining("VENTAS.GESTIONAR");

        when(actors.current()).thenReturn(new RequestActor(COMPANY, "u1", "Ana", Set.of("VENTAS.GESTIONAR")));
        when(support.subOrder(COMPANY, 2)).thenReturn(Optional.of(new SubOrderRef(2, "ORD-2", "SHIPPED", true)));
        when(support.addMessage(eq(COMPANY), eq(2L), eq("STORE"), eq("Ana"), anyString(), any())).thenReturn(9L);
        when(support.thread(COMPANY, 2)).thenReturn(Optional.of(new ThreadRow(2, "ORD-2", "CMP-1", "Vendedor", "Luis", "STORE",
                "Ya va en camino", AT, 2)));
        var thread = service.reply(2, "Ya va en camino");
        assertThat(thread.summary().awaitingReply()).isFalse();
        verify(hooks).orderMessage(2, 9);
    }

    /** Superficie de la ayuda con la compra sobre los servicios por operacion (antes la fachada StorefrontSupportService). */
    static class Threads {
        final ViewOrderSupportService viewService;
        final SendOrderMessageService messageService;
        final OpenOrderClaimService claimService;
        final ReplySupportThreadService replyService;

        Threads(SupportMessageSupport support) {
            this.viewService = new ViewOrderSupportService(support);
            this.messageService = new SendOrderMessageService(support);
            this.claimService = new OpenOrderClaimService(support);
            this.replyService = new ReplySupportThreadService(support);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderSupportDto view(String token, String clientKey) {
            return viewService.view(token, clientKey);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderSupportDto message(
                String token, com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderMessageRequest request, String clientKey) {
            return messageService.message(token, request, clientKey);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderSupportDto claim(
                String token, com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderClaimRequest request, String clientKey) {
            return claimService.claim(token, request, clientKey);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.PanelThreadDto reply(long orderId, String text) {
            return replyService.reply(orderId, text);
        }
    }
}
