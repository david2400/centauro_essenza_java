package com.essenza.draco.modules.marketplace.application.service.payout;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.ExportFile;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.FormatDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.ItemDto;
import com.essenza.draco.modules.marketplace.application.input.payout.ExportPayoutFileUseCase;
import com.essenza.draco.modules.marketplace.application.port.PayoutStore.BatchRow;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutFileLayout;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules.ItemStatus;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Archivo para cargar en el banco pagador con el formato elegido (vacío o 0 = genérico CSV). Sin los
 * pagos rechazados. {@code paymentDate}: fecha de aplicación (vacía = hoy). Solo COMISIONES.GESTIONAR.
 */
@Service
public class ExportPayoutFileService implements ExportPayoutFileUseCase {

    private final PayoutSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public ExportPayoutFileService(PayoutSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    @Transactional(readOnly = true)
    public ExportFile export(long batchId, Long formatId, LocalDate paymentDate) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        BatchRow batch = support.store.batch(actor.companyId(), batchId, false).orElseThrow(() -> PayoutSupport.notFound(batchId));
        FormatDto format = formatId == null || formatId == 0 ? PayoutFormatSupport.genericFormat()
                : support.store.format(formatId).map(PayoutFormatSupport::formatDto)
                        .orElseThrow(() -> new NotFoundException("No se encontró el formato " + formatId + "."));
        PayoutFileLayout.Layout layout = PayoutFormatSupport.toLayout(format.layout());
        List<PayoutFileLayout.Payment> payments = support.store.items(batchId).stream()
                .filter(i -> !ItemStatus.REJECTED.name().equals(i.status()))
                .sorted(java.util.Comparator.comparingLong(ItemDto::id))
                .map(i -> new PayoutFileLayout.Payment(i.sellerName(), i.sellerDoc(), i.holderName(), i.holderDocType(), i.holderDocNumber(),
                        i.bankName(), i.bankCode(), i.accountType(), i.keyType(), i.accountNumber(), i.amount(), i.currency()))
                .toList();
        MarketplaceRuleViolation.check(!payments.isEmpty(), "El lote no tiene pagos para el archivo.");
        String text = PayoutFileLayout.render(layout, batch.summary().number(), paymentDate == null ? LocalDate.now(clock) : paymentDate,
                payments);
        boolean bom = "UTF-8".equals(format.encoding()) && "csv".equals(format.extension());
        byte[] content = ((bom ? "\uFEFF" : "") + text).getBytes(java.nio.charset.Charset.forName(format.encoding()));
        String fileName = batch.summary().number() + (format.builtIn() ? "" : "-" + PayoutFormatSupport.codeOf(format.name()).toLowerCase(Locale.ROOT))
                + "." + format.extension();
        return new ExportFile(fileName, format.encoding(), format.extension(), content);
    }
}
