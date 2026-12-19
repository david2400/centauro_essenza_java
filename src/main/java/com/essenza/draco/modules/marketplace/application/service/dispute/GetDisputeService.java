package com.essenza.draco.modules.marketplace.application.service.dispute;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.dto.DisputeDtos.DisputeDetailDto;
import com.essenza.draco.modules.marketplace.application.input.dispute.GetDisputeUseCase;

/** Detalle del reclamo con acciones disponibles y auditoría. */
@Service
public class GetDisputeService implements GetDisputeUseCase {

    private final DisputeSupport support;

    public GetDisputeService(DisputeSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public DisputeDetailDto get(long id) {
        return support.detail(support.view(), id);
    }
}
