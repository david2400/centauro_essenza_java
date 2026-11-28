package com.essenza.draco.modules.sales.application.services.storefront;

import java.time.Clock;
import java.time.Duration;
import java.util.Locale;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PanelQuestionDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.QuestionDto;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontQuestionStore;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontQuestionStore.QuestionPage;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontQuestionStore.QuestionRow;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.modules.sales.domain.model.storefront.QuestionRules;
import com.essenza.draco.modules.sales.domain.model.storefront.RateLimiter;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Preguntas públicas sobre un producto, como en un marketplace: cualquiera pregunta (con límite por IP y sin datos de
 * contacto), el panel responde y solo las respondidas se publican. No se guarda quién preguntó.
 */
@Service
public class StorefrontQuestionService {

    static final String SALES_MANAGE = "VENTAS.GESTIONAR";
    static final String SALES_VIEW = "VENTAS.VER";
    static final int PUBLIC_PAGE = 5;
    static final int PANEL_PAGE = 20;
    private static final Set<String> STATUSES = Set.of("PENDING", "ANSWERED", "HIDDEN");

    private final StorefrontService store;
    private final StorefrontReadStore read;
    private final StorefrontQuestionStore questions;
    private final ActorProvider actors;
    private final Clock clock;
    private final RateLimiter askLimiter = new RateLimiter(5, Duration.ofHours(1), 10_000);

    @Autowired
    public StorefrontQuestionService(StorefrontService store, StorefrontReadStore read, StorefrontQuestionStore questions,
                                     ActorProvider actors) {
        this(store, read, questions, actors, Clock.systemUTC());
    }

    StorefrontQuestionService(StorefrontService store, StorefrontReadStore read, StorefrontQuestionStore questions,
                              ActorProvider actors, Clock clock) {
        this.store = store;
        this.read = read;
        this.questions = questions;
        this.actors = actors;
        this.clock = clock;
    }

    /** Preguntas respondidas del producto, la respuesta más reciente primero. */
    public PageDto<QuestionDto> answered(String slugOrId, int page) {
        long company = store.storeCompany();
        long product = product(slugOrId);
        int p = Math.max(0, Math.min(page, 200));
        QuestionPage found = questions.answered(company, product, p * PUBLIC_PAGE, PUBLIC_PAGE);
        return new PageDto<>(found.rows().stream()
                .map(r -> new QuestionDto(r.id(), r.question(), r.answer(), r.createdAt(), r.answeredAt())).toList(),
                p, PUBLIC_PAGE, found.total());
    }

    /** Deja una pregunta pendiente de respuesta. */
    public void ask(String slugOrId, String text, String clientKey) {
        long company = store.storeCompany();
        long product = product(slugOrId);
        String question = QuestionRules.question(text);
        if (!askLimiter.tryAcquire(clientKey == null ? "?" : clientKey, clock.instant())) {
            throw new ConflictException("Hiciste muchas preguntas seguidas. Inténtalo más tarde.");
        }
        questions.insert(company, product, question, clock.instant());
    }

    // ── Panel ──────────────────────────────────────────────────────────────

    /** Bandeja: pendientes (las más antiguas primero), respondidas u ocultas. */
    public PageDto<PanelQuestionDto> inbox(String status, int page) {
        actors.current().requireAny(SALES_VIEW, SALES_MANAGE);
        long company = store.storeCompany();
        String s = status == null || status.isBlank() ? "PENDING" : status.trim().toUpperCase(Locale.ROOT);
        if (!STATUSES.contains(s)) {
            throw new OrderRuleViolation("Estado no válido: usa PENDING, ANSWERED o HIDDEN.");
        }
        int p = Math.max(0, page);
        QuestionPage found = questions.byStatus(company, s, p * PANEL_PAGE, PANEL_PAGE);
        return new PageDto<>(found.rows().stream().map(StorefrontQuestionService::panel).toList(), p, PANEL_PAGE, found.total());
    }

    /** Responde una pendiente (o corrige la respuesta de una ya respondida). La respuesta tampoco lleva contactos. */
    public PanelQuestionDto answer(long id, String text) {
        RequestActor actor = actors.current().require(SALES_MANAGE);
        long company = store.storeCompany();
        String answer = QuestionRules.answer(text);
        QuestionRow row = questions.find(company, id).orElseThrow(() -> new NotFoundException("Pregunta no encontrada."));
        if ("HIDDEN".equals(row.status())) {
            throw new ConflictException("La pregunta está oculta: no se puede responder.");
        }
        if (!questions.resolve(company, id, row.status(), "ANSWERED", answer, by(actor), clock.instant())) {
            throw new ConflictException("La pregunta cambió mientras la respondías. Vuelve a cargarla.");
        }
        return panel(questions.find(company, id).orElseThrow());
    }

    /** Oculta una pregunta (spam, ofensiva o que no es sobre el producto): deja de publicarse. */
    public void hide(long id) {
        RequestActor actor = actors.current().require(SALES_MANAGE);
        long company = store.storeCompany();
        QuestionRow row = questions.find(company, id).orElseThrow(() -> new NotFoundException("Pregunta no encontrada."));
        if ("HIDDEN".equals(row.status())) {
            return;
        }
        if (!questions.resolve(company, id, row.status(), "HIDDEN", row.answer(), by(actor), clock.instant())) {
            throw new ConflictException("La pregunta cambió. Vuelve a cargarla.");
        }
    }

    private long product(String slugOrId) {
        if (slugOrId == null || !slugOrId.matches("[A-Za-z0-9-]{1,160}")) {
            throw new NotFoundException("Producto no encontrado.");
        }
        return read.productBySlug(slugOrId).orElseThrow(() -> new NotFoundException("Producto no encontrado."));
    }

    private static String by(RequestActor actor) {
        String id = actor.userId() == null ? "panel" : actor.userId();
        return id.length() > 50 ? id.substring(0, 50) : id;
    }

    private static PanelQuestionDto panel(QuestionRow r) {
        return new PanelQuestionDto(r.id(), r.productId(), r.productName(), r.productSlug(), r.question(), r.answer(), r.status(),
                r.createdAt(), r.answeredAt());
    }
}
