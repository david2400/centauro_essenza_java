package com.essenza.draco.modules.promotions.application.services;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PackItemInput;
import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionDto;
import com.essenza.draco.modules.promotions.application.dto.promotion.PromotionDtos.PromotionInput;
import com.essenza.draco.modules.promotions.application.output.repository.PromotionStore;
import com.essenza.draco.modules.promotions.domain.model.Promotion;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Promociones automáticas de la tienda desde el panel. Las crea solo la tienda (no los vendedores) y aplican a lo que
 * ella vende. Ver con VENTAS.VER o VENTAS.GESTIONAR; crear, editar y borrar con VENTAS.GESTIONAR. La empresa sale del
 * token, nunca del navegador.
 */
@Service
public class PromotionAdminService {

    static final String VIEW = "VENTAS.VER";
    static final String MANAGE = "VENTAS.GESTIONAR";
    static final ZoneId ZONE = ZoneId.of("America/Bogota");

    private final PromotionStore store;
    private final ActorProvider actors;
    private final Clock clock;

    @Autowired
    public PromotionAdminService(PromotionStore store, ActorProvider actors) {
        this(store, actors, Clock.systemUTC());
    }

    PromotionAdminService(PromotionStore store, ActorProvider actors, Clock clock) {
        this.store = store;
        this.actors = actors;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<PromotionDto> list() {
        RequestActor actor = actors.current().requireAny(VIEW, MANAGE);
        LocalDateTime now = now();
        return store.list(actor.companyId()).stream().map(p -> dto(p, now)).toList();
    }

    @Transactional(readOnly = true)
    public PromotionDto get(long id) {
        RequestActor actor = actors.current().requireAny(VIEW, MANAGE);
        return dto(found(actor.companyId(), id), now());
    }

    @Transactional
    public PromotionDto create(PromotionInput input) {
        RequestActor actor = actors.current().require(MANAGE);
        Promotion promotion = domain(null, input).validated();
        long id = store.save(actor.companyId(), promotion, actor.displayName());
        return dto(found(actor.companyId(), id), now());
    }

    @Transactional
    public PromotionDto update(long id, PromotionInput input) {
        RequestActor actor = actors.current().require(MANAGE);
        found(actor.companyId(), id);
        Promotion promotion = domain(id, input).validated();
        store.save(actor.companyId(), promotion, actor.displayName());
        return dto(found(actor.companyId(), id), now());
    }

    @Transactional
    public void delete(long id) {
        RequestActor actor = actors.current().require(MANAGE);
        if (!store.delete(actor.companyId(), id, actor.displayName())) {
            throw notFound(id);
        }
    }

    private Promotion found(long companyId, long id) {
        return store.find(companyId, id).orElseThrow(() -> notFound(id));
    }

    private LocalDateTime now() {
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

    private static NotFoundException notFound(long id) {
        return new NotFoundException("No se encontró la promoción " + id + ".");
    }
}
