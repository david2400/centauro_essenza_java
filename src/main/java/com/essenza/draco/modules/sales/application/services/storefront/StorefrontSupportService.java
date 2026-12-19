package com.essenza.draco.modules.sales.application.services.storefront;

import java.time.Clock;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderClaimRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderMessageRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderSupportDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.PanelThreadDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.SupportThreadDto;
import com.essenza.draco.modules.sales.application.input.storefront.ClienteHooksUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.GetSupportThreadUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.OpenOrderClaimUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.ReplySupportThreadUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.SearchSupportInboxUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.SendOrderMessageUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.ViewOrderSupportUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontSupportStore;
import com.essenza.draco.shared.common.marketplace.BuyerClaims;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Fachada delegante de la ayuda con la compra: la lógica vive en los servicios por operación de
 * este paquete (las anotaciones transaccionales aplican ahí). Los constructores crudos existen para
 * las pruebas que arman el servicio a mano; en producción Spring usa el constructor con los
 * servicios por operación.
 */
@Service
public class StorefrontSupportService {

    private final ViewOrderSupportUseCase viewSupport;
    private final SendOrderMessageUseCase sendMessage;
    private final OpenOrderClaimUseCase openClaim;
    private final SearchSupportInboxUseCase searchInbox;
    private final GetSupportThreadUseCase getThread;
    private final ReplySupportThreadUseCase replyThread;

    @Autowired
    public StorefrontSupportService(ViewOrderSupportUseCase viewSupport, SendOrderMessageUseCase sendMessage,
                                    OpenOrderClaimUseCase openClaim, SearchSupportInboxUseCase searchInbox,
                                    GetSupportThreadUseCase getThread, ReplySupportThreadUseCase replyThread) {
        this.viewSupport = viewSupport;
        this.sendMessage = sendMessage;
        this.openClaim = openClaim;
        this.searchInbox = searchInbox;
        this.getThread = getThread;
        this.replyThread = replyThread;
    }

    /** Constructor crudo para las pruebas que arman el servicio a mano. */
    public StorefrontSupportService(StorefrontService store, StorefrontSupportStore support, BuyerClaims claims,
                                    ClienteHooksUseCase hooks, ActorProvider actors) {
        this(store, support, claims, hooks, actors, Clock.systemUTC());
    }

    /** Constructor crudo con reloj fijo. */
    StorefrontSupportService(StorefrontService store, StorefrontSupportStore support, BuyerClaims claims, ClienteHooksUseCase hooks,
                             ActorProvider actors, Clock clock) {
        SupportMessageSupport shared = new SupportMessageSupport(store, support, claims, hooks, actors, clock);
        this.viewSupport = new ViewOrderSupportService(shared);
        this.sendMessage = new SendOrderMessageService(shared);
        this.openClaim = new OpenOrderClaimService(shared);
        this.searchInbox = new SearchSupportInboxService(shared);
        this.getThread = new GetSupportThreadService(shared);
        this.replyThread = new ReplySupportThreadService(shared);
    }

    public OrderSupportDto view(String token, String clientKey) {
        return viewSupport.view(token, clientKey);
    }

    public OrderSupportDto message(String token, OrderMessageRequest request, String clientKey) {
        return sendMessage.message(token, request, clientKey);
    }

    public OrderSupportDto claim(String token, OrderClaimRequest request, String clientKey) {
        return openClaim.claim(token, request, clientKey);
    }

    public PageDto<SupportThreadDto> inbox(boolean awaiting, int page) {
        return searchInbox.inbox(awaiting, page);
    }

    public PanelThreadDto thread(long orderId) {
        return getThread.thread(orderId);
    }

    public PanelThreadDto reply(long orderId, String text) {
        return replyThread.reply(orderId, text);
    }
}
