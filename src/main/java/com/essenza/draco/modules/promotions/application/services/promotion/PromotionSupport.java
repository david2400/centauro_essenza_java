package com.essenza.draco.modules.promotions.application.services.promotion;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PackItemInput;
import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionDto;
import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionInput;
import com.essenza.draco.modules.promotions.application.output.repository.PromotionStore;
import com.essenza.draco.modules.promotions.domain.model.Promotion;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Lógica compartida de las promociones automáticas de la tienda: permisos, armado del dominio
 * con sus reglas y el DTO con el estado al día en la zona de la tienda.
 */
@Service
public class PromotionSupport {

    static final String VIEW = "VENTAS.VER";
    static final String MANAGE = "VENTAS.GESTIONAR";
    static final ZoneId ZONE = ZoneId.of("America/Bogota");

    final PromotionStore store;
    final ActorProvider actors;
    final Clock clock;

    @Autowired
    public PromotionSupport(PromotionStore store, ActorProvider actors) {
        this(store, actors, Clock.systemUTC());
    }

    public PromotionSupport(PromotionStore store, ActorProvider actors, Clock clock) {
        this.store = store;
        this.actors = actors;
        this.clock = clock;
    }

    Promotion found(long companyId, long id) {
        return store.find(companyId, id).orElseThrow(() -> notFound(id));
    }

    LocalDateTime now() {
        return LocalDateTime.now(clock.withZone(ZONE));
    }

    static Promotion domain(Long id, PromotionInput input) {
        if (input == null) {
            throw new IllegalArgumentException("Faltan los datos de la promoción.");
        }
        Map<Long, Integer> pack = new LinkedHashMap<>();
        if (input.packItems() != null) {
            for (PackItemInput item : input.packItems()) {
                if (item == null || item.productId() == null || item.quantity() == null) {
                    throw new IllegalArgumentException("Cada producto del pack necesita producto y unidades.");
                }
                pack.merge(item.productId(), item.quantity(), Integer::sum);
            }
        }
        return new Promotion(id, input.name(), input.description(), input.type(), input.discountType(), input.discountValue(),
                input.buyQuantity(), input.payQuantity(), input.minQuantity(), input.packPrice(), Boolean.TRUE.equals(input.combinable()),
                input.active() == null || input.active(), input.startsAt(), input.endsAt(), input.productIds(), input.categoryIds(),
                pack);
    }

    static PromotionDto dto(Promotion p, LocalDateTime now) {
        return new PromotionDto(p.id(), p.name(), p.description(), p.type(), p.discountType(), p.discountValue(), p.buyQuantity(),
                p.payQuantity(), p.minQuantity(), p.packPrice(), p.combinable(), p.active(), p.startsAt(), p.endsAt(), p.productIds(),
                p.categoryIds(), p.packItems().entrySet().stream().map(e -> new PackItemInput(e.getKey(), e.getValue())).toList(),
                p.status(now));
    }

    static NotFoundException notFound(long id) {
        return new NotFoundException("No se encontró la promoción " + id + ".");
    }
}
