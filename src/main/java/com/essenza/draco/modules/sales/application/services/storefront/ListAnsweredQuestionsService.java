package com.essenza.draco.modules.sales.application.services.storefront;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.QuestionDto;
import com.essenza.draco.modules.sales.application.input.storefront.ListAnsweredQuestionsUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontQuestionStore.QuestionPage;

@Service
public class ListAnsweredQuestionsService implements ListAnsweredQuestionsUseCase {

    private final QuestionSupport support;

    public ListAnsweredQuestionsService(QuestionSupport support) {
        this.support = support;
    }

    /** Preguntas respondidas del producto, la respuesta más reciente primero. */
    @Override
    public PageDto<QuestionDto> answered(String slugOrId, int page) {
        long company = support.store.storeCompany();
        long product = support.product(slugOrId);
        int p = Math.max(0, Math.min(page, 200));
        QuestionPage found = support.questions.answered(company, product, p * QuestionSupport.PUBLIC_PAGE, QuestionSupport.PUBLIC_PAGE);
        return new PageDto<>(found.rows().stream()
                .map(r -> new QuestionDto(r.id(), r.question(), r.answer(), r.createdAt(), r.answeredAt())).toList(),
                p, QuestionSupport.PUBLIC_PAGE, found.total());
    }
}
