package com.essenza.draco.modules.sales.application.services.storefront;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PanelQuestionDto;
import com.essenza.draco.modules.sales.application.input.storefront.AnswerStorefrontQuestionUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontQuestionStore.QuestionRow;
import com.essenza.draco.modules.sales.domain.model.storefront.QuestionRules;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class AnswerStorefrontQuestionService implements AnswerStorefrontQuestionUseCase {

    private final QuestionSupport support;

    public AnswerStorefrontQuestionService(QuestionSupport support) {
        this.support = support;
    }

    /** Responde una pendiente (o corrige la respuesta de una ya respondida). La respuesta tampoco lleva contactos. */
    @Override
    public PanelQuestionDto answer(long id, String text) {
        RequestActor actor = support.actors.current().require(QuestionSupport.SALES_MANAGE);
        long company = support.store.storeCompany();
        String answer = QuestionRules.answer(text);
        QuestionRow row = support.questions.find(company, id).orElseThrow(() -> new NotFoundException("Pregunta no encontrada."));
        if ("HIDDEN".equals(row.status())) {
            throw new ConflictException("La pregunta está oculta: no se puede responder.");
        }
        if (!support.questions.resolve(company, id, row.status(), "ANSWERED", answer, QuestionSupport.by(actor), support.clock.instant())) {
            throw new ConflictException("La pregunta cambió mientras la respondías. Vuelve a cargarla.");
        }
        return QuestionSupport.panel(support.questions.find(company, id).orElseThrow());
    }
}
