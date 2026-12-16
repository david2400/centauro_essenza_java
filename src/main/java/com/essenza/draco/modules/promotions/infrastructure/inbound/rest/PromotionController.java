package com.essenza.draco.modules.promotions.infrastructure.inbound.rest;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionDto;
import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionInput;
import com.essenza.draco.modules.promotions.application.services.PromotionAdminService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/** Promociones automáticas de la tienda (panel): oferta con tiempo, lleva X paga Y, pack y descuento por cantidad. */
@RestController
@RequestMapping("/promotions/campaigns")
@Tag(name = "Promotions", description = "Promociones automáticas de la tienda en línea")
public class PromotionController {

    private final PromotionAdminService promotions;

    public PromotionController(PromotionAdminService promotions) {
        this.promotions = promotions;
    }

    @Operation(summary = "List promotions", description = "Promociones de la empresa (las más recientes primero) con su estado: "
            + "INACTIVE, SCHEDULED, RUNNING o ENDED. Requiere VENTAS.VER o VENTAS.GESTIONAR.")
    @GetMapping
    public ResponseEntity<List<PromotionDto>> list() {
        return ResponseEntity.ok(promotions.list());
    }

    @Operation(summary = "Get promotion")
    @GetMapping("/{id}")
    public ResponseEntity<PromotionDto> get(@PathVariable long id) {
        return ResponseEntity.ok(promotions.get(id));
    }

    @Operation(summary = "Create promotion", description = "Según type: TIMED_PRICE (discountType PERCENT/AMOUNT, discountValue y "
            + "endsAt), BUY_X_PAY_Y (buyQuantity, payQuantity), QUANTITY_DISCOUNT (discountType, discountValue, minQuantity) o PACK "
            + "(packPrice, packItems). Los que no son pack aplican a productIds y/o categoryIds. combinable: se suma con un cupón. "
            + "Requiere VENTAS.GESTIONAR.")
    @PostMapping
    public ResponseEntity<PromotionDto> create(@RequestBody PromotionInput input) {
        PromotionDto created = promotions.create(input);
        return ResponseEntity.created(URI.create("/promotions/campaigns/" + created.id())).body(created);
    }

    @Operation(summary = "Update promotion", description = "Reemplaza la promoción (mismos campos que al crearla).")
    @PutMapping("/{id}")
    public ResponseEntity<PromotionDto> update(@PathVariable long id, @RequestBody PromotionInput input) {
        return ResponseEntity.ok(promotions.update(id, input));
    }

    @Operation(summary = "Delete promotion", description = "Borrado lógico: deja de aplicarse de inmediato.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        promotions.delete(id);
        return ResponseEntity.noContent().build();
    }
}
