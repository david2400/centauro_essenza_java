package com.essenza.draco.modules.sales.application.services.storefront;

import java.time.Clock;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PanelQuestionDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.QuestionDto;
import com.essenza.draco.modules.sales.application.input.storefront.AnswerStorefrontQuestionUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.AskStorefrontQuestionUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.HideStorefrontQuestionUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.ListAnsweredQuestionsUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.SearchQuestionInboxUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontQuestionStore;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReadStore;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Fachada delegante de las preguntas públicas de la tienda: la lógica vive en los servicios por
 * operación de este paquete. Los constructores crudos existen para las pruebas que arman el
 * servicio a mano; en producción Spring usa el constructor con los servicios por operación.
 */
@Service
public class StorefrontQuestionService {

    private final ListAnsweredQuestionsUseCase listAnswered;
    private final AskStorefrontQuestionUseCase askQuestion;
    private final SearchQuestionInboxUseCase searchInbox;
    private final AnswerStorefrontQuestionUseCase answerQuestion;
    private final HideStorefrontQuestionUseCase hideQuestion;

    @Autowired
    public StorefrontQuestionService(ListAnsweredQuestionsUseCase listAnswered, AskStorefrontQuestionUseCase askQuestion,
                                     SearchQuestionInboxUseCase searchInbox, AnswerStorefrontQuestionUseCase answerQuestion,
                                     HideStorefrontQuestionUseCase hideQuestion) {
        this.listAnswered = listAnswered;
        this.askQuestion = askQuestion;
        this.searchInbox = searchInbox;
        this.answerQuestion = answerQuestion;
        this.hideQuestion = hideQuestion;
    }

    /** Constructor crudo para las pruebas que arman el servicio a mano. */
    public StorefrontQuestionService(StorefrontService store, StorefrontReadStore read, StorefrontQuestionStore questions,
                                     ActorProvider actors) {
        this(store, read, questions, actors, Clock.systemUTC());
    }

    /** Constructor crudo con reloj fijo. */
    StorefrontQuestionService(StorefrontService store, StorefrontReadStore read, StorefrontQuestionStore questions,
                              ActorProvider actors, Clock clock) {
        QuestionSupport support = new QuestionSupport(store, read, questions, actors, clock);
        this.listAnswered = new ListAnsweredQuestionsService(support);
        this.askQuestion = new AskStorefrontQuestionService(support);
        this.searchInbox = new SearchQuestionInboxService(support);
        this.answerQuestion = new AnswerStorefrontQuestionService(support);
        this.hideQuestion = new HideStorefrontQuestionService(support);
    }

    public PageDto<QuestionDto> answered(String slugOrId, int page) {
        return listAnswered.answered(slugOrId, page);
    }

    public void ask(String slugOrId, String text, String clientKey) {
        askQuestion.ask(slugOrId, text, clientKey);
    }

    public PageDto<PanelQuestionDto> inbox(String status, int page) {
        return searchInbox.inbox(status, page);
    }

    public PanelQuestionDto answer(long id, String text) {
        return answerQuestion.answer(id, text);
    }

    public void hide(long id) {
        hideQuestion.hide(id);
    }
}
