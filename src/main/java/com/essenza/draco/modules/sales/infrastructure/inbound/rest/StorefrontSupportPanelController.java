package com.essenza.draco.modules.sales.infrastructure.inbound.rest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.PanelThreadDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.ReplyRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.SupportThreadDto;
import com.essenza.draco.modules.sales.application.input.storefront.GetSupportThreadUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.ReplySupportThreadUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.SearchSupportInboxUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/** Bandeja de mensajes de la tienda en línea (VENTAS.VER para leer, VENTAS.GESTIONAR para responder). */
@RestController
@RequestMapping("/sales/storefront/messages")
@Tag(name = "Storefront", description = "Mensajes de los compradores")
public class StorefrontSupportPanelController {

    private final SearchSupportInboxUseCase supportInbox;
    private final GetSupportThreadUseCase supportThread;
    private final ReplySupportThreadUseCase replyThread;

    public StorefrontSupportPanelController(SearchSupportInboxUseCase supportInbox, GetSupportThreadUseCase supportThread,
                                            ReplySupportThreadUseCase replyThread) {
        this.supportInbox = supportInbox;
        this.supportThread = supportThread;
        this.replyThread = replyThread;
    }

    @Operation(summary = "Inbox", description = "Conversaciones, la más reciente primero. status=AWAITING: las que esperan respuesta.")
    @GetMapping
    public PageDto<SupportThreadDto> inbox(@RequestParam(defaultValue = "AWAITING") String status, @RequestParam(defaultValue = "0") int page) {
        return supportInbox.inbox(!"ALL".equalsIgnoreCase(status), page);
    }

    @GetMapping("/{orderId}")
    public PanelThreadDto thread(@PathVariable long orderId) {
        return supportThread.thread(orderId);
    }

    @Operation(summary = "Reply", description = "Responder al comprador (se le avisa por correo y en su cuenta).")
    @PostMapping("/{orderId}/reply")
    public PanelThreadDto reply(@PathVariable long orderId, @RequestBody ReplyRequest request) {
        return replyThread.reply(orderId, request == null ? null : request.message());
    }
}
