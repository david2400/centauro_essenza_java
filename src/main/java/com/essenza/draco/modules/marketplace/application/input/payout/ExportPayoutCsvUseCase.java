package com.essenza.draco.modules.marketplace.application.input.payout;

/** CSV genérico del lote (números completos: solo COMISIONES.GESTIONAR). */
public interface ExportPayoutCsvUseCase {

    String exportCsv(long batchId);
}
