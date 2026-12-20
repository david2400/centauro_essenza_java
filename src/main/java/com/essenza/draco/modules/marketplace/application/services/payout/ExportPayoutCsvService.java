package com.essenza.draco.modules.marketplace.application.services.payout;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.input.payout.ExportPayoutCsvUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.ExportPayoutFileUseCase;

/** CSV genérico del lote (números completos: solo COMISIONES.GESTIONAR). */
@Service
public class ExportPayoutCsvService implements ExportPayoutCsvUseCase {

    private final ExportPayoutFileUseCase exportFile;

    public ExportPayoutCsvService(ExportPayoutFileUseCase exportFile) {
        this.exportFile = exportFile;
    }

    @Override
    @Transactional(readOnly = true)
    public String exportCsv(long batchId) {
        return new String(exportFile.export(batchId, null, null).content(), java.nio.charset.StandardCharsets.UTF_8).replace("\uFEFF", "");
    }
}
