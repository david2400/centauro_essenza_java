package com.essenza.draco.modules.sales.infrastructure.inbound.rest;

import com.essenza.draco.shared.common.web.ClientKeys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderClaimRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderMessageRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontSupportDtos.OrderSupportDto;
import com.essenza.draco.modules.sales.application.services.storefront.StorefrontSupportService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

/** Ayuda con la compra desde el enlace privado del pedido (público: el enlace es la llave). */
@RestController
@RequestMapping("/storefront/orders/{token}")
@Tag(name = "Storefront", description = "Tienda en línea")
public class StorefrontSupportController {

    private final StorefrontSupportService support;
    private final boolean trustForwarded;

    public StorefrontSupportController(StorefrontSupportService support,
                                       @Value("${essenza.storefront.trust-forwarded-for:false}") boolean trustForwarded) {
        this.support = support;
        this.trustForwarded = trustForwarded;
    }

    @Operation(summary = "Order support", description = "Mensajes y reclamo de cada subpedido.")
    @GetMapping("/support")
    public ResponseEntity<OrderSupportDto> view(@PathVariable String token, HttpServletRequest http) {
        return ok(support.view(token, ClientKeys.of(http, trustForwarded)));
    }

    @Operation(summary = "Message", description = "Escribir a la tienda sobre un subpedido (sin datos de contacto).")
    @PostMapping("/messages")
    public ResponseEntity<OrderSupportDto> message(@PathVariable String token, @RequestBody OrderMessageRequest request,
                                                   HttpServletRequest http) {
        return ok(support.message(token, request, ClientKeys.of(http, trustForwarded)));
    }

    @Operation(summary = "Claim", description = "Reclamo contra el subpedido de un vendedor externo; la tienda media y decide.")
    @PostMapping("/claims")
    public ResponseEntity<OrderSupportDto> claim(@PathVariable String token, @RequestBody OrderClaimRequest request,
                                                 HttpServletRequest http) {
        return ok(support.claim(token, request, ClientKeys.of(http, trustForwarded)));
    }

    private static <T> ResponseEntity<T> ok(T body) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(body);
    }
}
