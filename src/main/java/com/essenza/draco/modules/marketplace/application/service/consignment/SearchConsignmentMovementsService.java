package com.essenza.draco.modules.marketplace.application.service.consignment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.MovementDto;
import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.MovementFilter;
import com.essenza.draco.modules.marketplace.application.input.consignment.SearchConsignmentMovementsUseCase;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.consignment.ConsignmentRules.MovementKind;

/** Movimientos de consignación con paginado en servidor. */
@Service
public class SearchConsignmentMovementsService implements SearchConsignmentMovementsUseCase {

    private final ConsignmentSupport support;

    public SearchConsignmentMovementsService(ConsignmentSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MovementDto> movements(MovementFilter filter, Pageable pageable) {
        if (filter.kind() != null && !filter.kind().isBlank()) {
            try {
                MovementKind.valueOf(filter.kind().trim().toUpperCase(java.util.Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                throw new MarketplaceRuleViolation("Tipo de movimiento no válido: " + filter.kind() + ".");
            }
        }
        return support.store.movements(support.view().companyId(), filter, pageable);
    }
}
