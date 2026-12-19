package com.essenza.draco.modules.sales.application.services.storefront;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.input.storefront.AskStorefrontQuestionUseCase;
import com.essenza.draco.modules.sales.domain.model.storefront.QuestionRules;
import com.essenza.draco.shared.exceptions.ConflictException;

@Service
public class AskStorefrontQuestionService implements AskStorefrontQuestionUseCase {

    private final QuestionSupport support;

    public AskStorefrontQuestionService(QuestionSupport support) {
        this.support = support;
    }

    /** Deja una pregunta pendiente de respuesta. */
    @Override
    public void ask(String slugOrId, String text, String clientKey) {
        long company = support.store.storeCompany();
        long product = support.product(slugOrId);
        String question = QuestionRules.question(text);
        if (!support.askLimiter.tryAcquire(clientKey == null ? "?" : clientKey, support.clock.instant())) {
            throw new ConflictException("Hiciste muchas preguntas seguidas. Inténtalo más tarde.");
        }
        support.questions.insert(company, product, question, support.clock.instant());
    }
}
