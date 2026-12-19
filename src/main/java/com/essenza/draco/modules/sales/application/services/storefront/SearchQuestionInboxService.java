package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.Locale;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PanelQuestionDto;
import com.essenza.draco.modules.sales.application.input.storefront.SearchQuestionInboxUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontQuestionStore.QuestionPage;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;

@Service
public class SearchQuestionInboxService implements SearchQuestionInboxUseCase {

    private final QuestionSupport support;

    public SearchQuestionInboxService(QuestionSupport support) {
        this.support = support;
    }

    /** Bandeja: pendientes (las más antiguas primero), respondidas u ocultas. */
    @Override
    public PageDto<PanelQuestionDto> inbox(String status, int page) {
        support.actors.current().requireAny(QuestionSupport.SALES_VIEW, QuestionSupport.SALES_MANAGE);
        long company = support.store.storeCompany();
        String s = status == null || status.isBlank() ? "PENDING" : status.trim().toUpperCase(Locale.ROOT);
        if (!QuestionSupport.STATUSES.contains(s)) {
            throw new OrderRuleViolation("Estado no válido: usa PENDING, ANSWERED o HIDDEN.");
        }
        int p = Math.max(0, page);
        QuestionPage found = support.questions.byStatus(company, s, p * QuestionSupport.PANEL_PAGE, QuestionSupport.PANEL_PAGE);
        return new PageDto<>(found.rows().stream().map(QuestionSupport::panel).toList(), p, QuestionSupport.PANEL_PAGE, found.total());
    }
}
