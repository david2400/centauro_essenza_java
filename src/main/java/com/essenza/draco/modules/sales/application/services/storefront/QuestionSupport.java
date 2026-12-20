package com.essenza.draco.modules.sales.application.services.storefront;

import java.time.Clock;
import java.time.Duration;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PanelQuestionDto;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontQuestionStore;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontQuestionStore.QuestionRow;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;
import com.essenza.draco.modules.sales.domain.model.storefront.RateLimiter;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Lógica compartida de las preguntas públicas de la tienda: producto por slug o id, límite de
 * preguntas por cliente y armado de la fila del panel. No se guarda quién preguntó.
 */
@Service
public class QuestionSupport {

    static final String SALES_MANAGE = "VENTAS.GESTIONAR";
    static final String SALES_VIEW = "VENTAS.VER";
    static final int PUBLIC_PAGE = 5;
    static final int PANEL_PAGE = 20;
    static final java.util.Set<String> STATUSES = java.util.Set.of("PENDING", "ANSWERED", "HIDDEN");

    final StorefrontSupport storefront;
    final StorefrontReadStore read;
    final StorefrontQuestionStore questions;
    final ActorProvider actors;
    final Clock clock;
    final RateLimiter askLimiter = new RateLimiter(5, Duration.ofHours(1), 10_000);

    public QuestionSupport(StorefrontSupport storefront, StorefrontReadStore read, StorefrontQuestionStore questions,
                           ActorProvider actors, Clock clock) {
        this.storefront = storefront;
        this.read = read;
        this.questions = questions;
        this.actors = actors;
        this.clock = clock;
    }

    long company() {
        return storefront.company();
    }

    long purchaseFor(String token, String clientKey) {
        return storefront.purchaseOf(token, storefront.company(), clientKey);
    }

    long product(String slugOrId) {
        if (slugOrId == null || !slugOrId.matches("[A-Za-z0-9-]{1,160}")) {
            throw new NotFoundException("Producto no encontrado.");
        }
        return read.productBySlug(slugOrId).orElseThrow(() -> new NotFoundException("Producto no encontrado."));
    }

    static String by(RequestActor actor) {
        String id = actor.userId() == null ? "panel" : actor.userId();
        return id.length() > 50 ? id.substring(0, 50) : id;
    }

    static PanelQuestionDto panel(QuestionRow r) {
        return new PanelQuestionDto(r.id(), r.productId(), r.productName(), r.productSlug(), r.question(), r.answer(), r.status(),
                r.createdAt(), r.answeredAt());
    }
}
