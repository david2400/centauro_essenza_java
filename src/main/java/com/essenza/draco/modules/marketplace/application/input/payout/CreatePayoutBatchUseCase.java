package com.essenza.draco.modules.marketplace.application.input.payout;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BatchDetailDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.CreateBatchRequest;

/** Arma un lote con los vendedores elegidos (o todos los que tengan saldo liberado). */
public interface CreatePayoutBatchUseCase {

    BatchDetailDto create(CreateBatchRequest request);
}
