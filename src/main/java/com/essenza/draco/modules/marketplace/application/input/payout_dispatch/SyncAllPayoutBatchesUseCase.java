package com.essenza.draco.modules.marketplace.application.input.payout_dispatch;

/** Sincronizador programado: todos los lotes en dispersión. Uno que falle no detiene los demás. */
public interface SyncAllPayoutBatchesUseCase {

    int syncAll();
}
