package com.essenza.draco.modules.marketplace.application.input.payout_dispatch;

import java.util.List;

/** Aviso del proveedor: solo dispara la consulta del lote al que se refiere (si existe). */
public interface HandlePayoutProviderEventUseCase {

    void onProviderEvent(List<String> candidateIds);
}
