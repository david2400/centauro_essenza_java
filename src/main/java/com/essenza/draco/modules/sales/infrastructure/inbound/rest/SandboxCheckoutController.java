package com.essenza.draco.modules.sales.infrastructure.inbound.rest;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Optional;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;

import com.essenza.draco.modules.sales.application.input.payment.SimulateSandboxPaymentUseCase;

/**
 * Página de pago del simulador: muestra el monto y deja aprobar o rechazar. La decisión entra por
 * el mismo camino que un webhook real (firmado), y luego vuelve a la URL de retorno.
 */
@Hidden
@RestController
@RequestMapping("/sales/payments/sandbox")
@RequiredArgsConstructor
public class SandboxCheckoutController {

    private final SimulateSandboxPaymentUseCase sandbox;

    @GetMapping(value = "/{reference}", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> page(@PathVariable String reference,
                                       @RequestParam(value = "amount", required = false) BigDecimal amount,
                                       @RequestParam(value = "order", required = false) Long order,
                                       @RequestParam(value = "return", required = false) String returnUrl) {
        return sandbox.checkoutPage(reference, amount, order, returnUrl)
                .map(html -> ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(html))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{reference}")
    public ResponseEntity<String> decide(@PathVariable String reference,
                                         @RequestParam("decision") String decision,
                                         @RequestParam(value = "amount", required = false) BigDecimal amount,
                                         @RequestParam(value = "return", required = false) String returnUrl) {
        Optional<SimulateSandboxPaymentUseCase.Decision> result = sandbox.decide(reference, decision, amount, returnUrl);
        if (result.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        SimulateSandboxPaymentUseCase.Decision applied = result.get();
        if (applied.redirectUrl() == null) {
            return ResponseEntity.ok().contentType(MediaType.TEXT_HTML)
                    .body("<!doctype html><meta charset='utf-8'><p style='font-family:sans-serif'>Pago "
                            + ("APPROVED".equals(applied.status()) ? "aprobado" : "rechazado") + ". Ya puedes cerrar esta ventana.</p>");
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(applied.redirectUrl()));
        return new ResponseEntity<>(headers, HttpStatus.SEE_OTHER);
    }
}
