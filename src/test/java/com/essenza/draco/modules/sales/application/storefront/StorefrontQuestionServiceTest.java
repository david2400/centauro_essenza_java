package com.essenza.draco.modules.sales.application.storefront;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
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

import com.essenza.draco.modules.sales.application.output.storefront.StorefrontQuestionStore;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontQuestionStore.QuestionPage;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontQuestionStore.QuestionRow;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;
import com.essenza.draco.modules.sales.application.services.storefront.AnswerStorefrontQuestionService;
import com.essenza.draco.modules.sales.application.services.storefront.AskStorefrontQuestionService;
import com.essenza.draco.modules.sales.application.services.storefront.HideStorefrontQuestionService;
import com.essenza.draco.modules.sales.application.services.storefront.ListAnsweredQuestionsService;
import com.essenza.draco.modules.sales.application.services.storefront.QuestionSupport;
import com.essenza.draco.modules.sales.application.services.storefront.SearchQuestionInboxService;
import com.essenza.draco.modules.sales.application.services.storefront.StorefrontSupport;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

class StorefrontQuestionServiceTest {

    static final long COMPANY = 7;
    StorefrontSupport storefront = mock(StorefrontSupport.class);
    StorefrontReadStore read = mock(StorefrontReadStore.class);
    StorefrontQuestionStore questions = mock(StorefrontQuestionStore.class);
    ActorProvider actors = mock(ActorProvider.class);
    QuestionSupport support = new QuestionSupport(storefront, read, questions, actors, java.time.Clock.systemUTC());
    Questions service = new Questions(support);

    @BeforeEach
    void setUp() {
        when(storefront.company()).thenReturn(COMPANY);
        when(read.productBySlug("camisa-lino")).thenReturn(Optional.of(3L));
    }

    /** Superficie de las preguntas sobre los servicios por operacion (antes la fachada StorefrontQuestionService). */
    static class Questions {
        final ListAnsweredQuestionsService answeredService;
        final AskStorefrontQuestionService askService;
        final SearchQuestionInboxService inboxService;
        final AnswerStorefrontQuestionService answerService;
        final HideStorefrontQuestionService hideService;

        Questions(QuestionSupport support) {
            this.answeredService = new ListAnsweredQuestionsService(support);
            this.askService = new AskStorefrontQuestionService(support);
            this.inboxService = new SearchQuestionInboxService(support);
            this.answerService = new AnswerStorefrontQuestionService(support);
            this.hideService = new HideStorefrontQuestionService(support);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto<com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.QuestionDto> answered(String slugOrId, int page) {
            return answeredService.answered(slugOrId, page);
        }

        void ask(String slugOrId, String text, String clientKey) {
            askService.ask(slugOrId, text, clientKey);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto<com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PanelQuestionDto> inbox(String status, int page) {
            return inboxService.inbox(status, page);
        }

        com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PanelQuestionDto answer(long id, String text) {
            return answerService.answer(id, text);
        }

        void hide(long id) {
            hideService.hide(id);
        }
    }

    static QuestionRow row(long id, String status, String answer) {
        return new QuestionRow(id, 3, "Camisa", "camisa-lino", "¿Viene en talla L?", answer, status,
                Instant.parse("2026-11-01T10:00:00Z"), answer == null ? null : Instant.parse("2026-11-02T10:00:00Z"));
    }

    @Test
    void publishesOnlyAnsweredQuestions() {
        when(questions.answered(COMPANY, 3, 5, 5)).thenReturn(new QuestionPage(List.of(row(1, "ANSWERED", "Sí")), 6));
        var page = service.answered("camisa-lino", 1);
        assertThat(page.total()).isEqualTo(6);
        assertThat(page.items()).singleElement().satisfies(q -> assertThat(q.answer()).isEqualTo("Sí"));
        assertThatThrownBy(() -> service.answered("x' OR 1=1", 0)).isInstanceOf(NotFoundException.class);
        verify(read, never()).productBySlug("x' OR 1=1");
    }

    @Test
    void askValidatesTextAndLimitsPerClient() {
        service.ask("camisa-lino", "  ¿Viene en talla L?  ", "1.1.1.1");
        verify(questions).insert(eq(COMPANY), eq(3L), eq("¿Viene en talla L?"), any());
        assertThatThrownBy(() -> service.ask("camisa-lino", "Mi WhatsApp es este", "1.1.1.1")).isInstanceOf(OrderRuleViolation.class);
        for (int i = 0; i < 5; i++) {
            service.ask("camisa-lino", "¿Pregunta número " + i + "?", "2.2.2.2");
        }
        assertThatThrownBy(() -> service.ask("camisa-lino", "¿Una pregunta más?", "2.2.2.2")).isInstanceOf(ConflictException.class);
        when(read.productBySlug("no-existe")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.ask("no-existe", "¿Viene en talla L?", "3.3.3.3")).isInstanceOf(NotFoundException.class);
    }

    @Test
    void panelNeedsPermissionAndAnswersOnlyVisibleQuestions() {
        when(actors.current()).thenReturn(new RequestActor(COMPANY, "u1", "Ana", Set.of("VENTAS.VER")));
        assertThatThrownBy(() -> service.answer(1, "Sí, hay talla L")).isInstanceOf(RuntimeException.class)
                .hasMessageContaining("VENTAS.GESTIONAR");
        when(questions.byStatus(COMPANY, "PENDING", 0, 20)).thenReturn(new QuestionPage(List.of(row(1, "PENDING", null)), 1));
        assertThat(service.inbox(null, 0).items()).hasSize(1);
        assertThatThrownBy(() -> service.inbox("OTRO", 0)).isInstanceOf(OrderRuleViolation.class);

        when(actors.current()).thenReturn(new RequestActor(COMPANY, "u1", "Ana", Set.of("VENTAS.GESTIONAR")));
        when(questions.find(COMPANY, 1)).thenReturn(Optional.of(row(1, "PENDING", null)), Optional.of(row(1, "ANSWERED", "Sí, hay talla L")));
        when(questions.resolve(eq(COMPANY), eq(1L), eq("PENDING"), eq("ANSWERED"), eq("Sí, hay talla L"), eq("u1"), any()))
                .thenReturn(true);
        assertThat(service.answer(1, "Sí, hay talla L").status()).isEqualTo("ANSWERED");
        assertThatThrownBy(() -> service.answer(1, "Escríbeme a ana@x.co")).isInstanceOf(OrderRuleViolation.class);

        when(questions.find(COMPANY, 2)).thenReturn(Optional.of(row(2, "HIDDEN", null)));
        assertThatThrownBy(() -> service.answer(2, "Respuesta")).isInstanceOf(ConflictException.class);
        service.hide(2); // ya oculta: no hace nada
        verify(questions, never()).resolve(anyLong(), eq(2L), anyString(), anyString(), any(), anyString(), any());
    }
}
