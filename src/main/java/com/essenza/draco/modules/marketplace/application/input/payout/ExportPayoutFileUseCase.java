package com.essenza.draco.modules.marketplace.application.input.payout;

import java.time.LocalDate;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.ExportFile;

/** Archivo para cargar en el banco pagador con el formato elegido (vacío o 0 = genérico CSV). */
public interface ExportPayoutFileUseCase {

    ExportFile export(long batchId, Long formatId, LocalDate paymentDate);
}
