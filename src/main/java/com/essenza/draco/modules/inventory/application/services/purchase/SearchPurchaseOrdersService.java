package com.essenza.draco.modules.inventory.application.services.purchase;

import java.time.LocalDate;
import java.util.Locale;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OrderSummaryDto;
import com.essenza.draco.modules.inventory.application.input.purchase.SearchPurchaseOrdersUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules.PurchaseRuleViolation;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class SearchPurchaseOrdersService implements SearchPurchaseOrdersUseCase {
    private final PurchaseOrderStore store;
    private final PurchaseOrderSupport support;

    @Override
    public Page<OrderSummaryDto> search(String status, Long supplierId, String q, Pageable pageable) {
        var actor = support.view();
        String s = status == null || status.isBlank() ? null : status.trim().toUpperCase(Locale.ROOT);
        if (s != null && !"OPEN".equals(s) && !"OVERDUE".equals(s)) {
            try {
                s = Status.valueOf(s).name();
            } catch (IllegalArgumentException ex) {
                throw new PurchaseRuleViolation("Estado no válido: " + status + ".");
            }
        }
        return store.search(actor.companyId(), s, supplierId, q, LocalDate.now(support.clock()), pageable);
    }
}
