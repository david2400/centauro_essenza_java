package com.essenza.draco.modules.marketplace.application.service.dispute;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.DisputeSummaryDto;
import com.essenza.draco.modules.marketplace.application.input.dispute.SearchDisputesUseCase;
import com.essenza.draco.modules.marketplace.domain.dispute.DisputeWorkflow;
import com.essenza.draco.modules.marketplace.domain.dispute.DisputeWorkflow.Status;
import com.essenza.draco.shared.security.RequestActor;

/** Busca reclamos por estado, vendedor y texto con paginado en servidor. */
@Service
public class SearchDisputesService implements SearchDisputesUseCase {

    private final DisputeSupport support;

    public SearchDisputesService(DisputeSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DisputeSummaryDto> search(String status, Long sellerId, String q, Pageable pageable) {
        RequestActor actor = support.view();
        String s = status == null || status.isBlank() ? null : status.trim().toUpperCase(java.util.Locale.ROOT);
        if (s != null && !"OVERDUE".equals(s) && !"ACTIVE".equals(s)) {
            s = DisputeWorkflow.parse(Status.class, s, "El estado").name();
        }
        return support.store.search(actor.companyId(), s, sellerId, q, LocalDate.now(support.clock), pageable);
    }
}
