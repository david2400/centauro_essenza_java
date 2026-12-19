package com.essenza.draco.modules.sales.application.services.storefront;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.input.storefront.HideStorefrontQuestionUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontQuestionStore.QuestionRow;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.RequestActor;

@Service
public class HideStorefrontQuestionService implements HideStorefrontQuestionUseCase {

    private final QuestionSupport support;

    public HideStorefrontQuestionService(QuestionSupport support) {
        this.support = support;
    }

    /** Oculta una pregunta (spam, ofensiva o que no es sobre el producto): deja de publicarse. */
    @Override
    public void hide(long id) {
        RequestActor actor = support.actors.current().require(QuestionSupport.SALES_MANAGE);
        long company = support.store.storeCompany();
        QuestionRow row = support.questions.find(company, id).orElseThrow(() -> new NotFoundException("Pregunta no encontrada."));
        if ("HIDDEN".equals(row.status())) {
            return;
        }
        if (!support.questions.resolve(company, id, row.status(), "HIDDEN", row.answer(), QuestionSupport.by(actor), support.clock.instant())) {
            throw new ConflictException("La pregunta cambió. Vuelve a cargarla.");
        }
    }
}
