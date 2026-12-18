package com.essenza.draco.modules.marketplace.application.service.payout;

import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BatchSummaryDto;
import com.essenza.draco.modules.marketplace.application.input.payout.SearchPayoutBatchesUseCase;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules.BatchStatus;
import com.essenza.draco.shared.security.RequestActor;

/** Busca lotes de pagos por estado con paginado en servidor. */
@Service
public class SearchPayoutBatchesService implements SearchPayoutBatchesUseCase {

    private final PayoutSupport support;

    public SearchPayoutBatchesService(PayoutSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BatchSummaryDto> search(String status, Pageable pageable) {
        RequestActor actor = support.view();
        String s = status == null || status.isBlank() ? null : status.trim().toUpperCase(Locale.ROOT);
        if (s != null) {
            try {
                BatchStatus.valueOf(s);
            } catch (IllegalArgumentException ex) {
                throw new MarketplaceRuleViolation("Estado no válido: " + status + ".");
            }
        }
        return support.store.search(actor.companyId(), s, pageable);
    }
}
