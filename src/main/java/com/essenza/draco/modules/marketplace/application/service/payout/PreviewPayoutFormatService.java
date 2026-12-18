package com.essenza.draco.modules.marketplace.application.service.payout;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.FormatPreviewDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.LayoutDto;
import com.essenza.draco.modules.marketplace.application.input.payout.PreviewPayoutFormatUseCase;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutFileLayout;
import com.essenza.draco.shared.security.ActorProvider;

/** Muestra del archivo con dos pagos de ejemplo (para configurar el formato sin un lote real). */
@Service
public class PreviewPayoutFormatService implements PreviewPayoutFormatUseCase {

    private final ActorProvider actors;
    private final Clock clock;

    public PreviewPayoutFormatService(ActorProvider actors, Clock marketplaceClock) {
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    @Transactional(readOnly = true)
    public FormatPreviewDto previewFormat(LayoutDto dto) {
        actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        PayoutFileLayout.Layout layout = PayoutFormatSupport.toLayout(dto);
        PayoutFileLayout.check(layout);
        List<PayoutFileLayout.Payment> sample = List.of(
                new PayoutFileLayout.Payment("Moda Andina SAS", "NIT 900123456", "Moda Andina SAS", "NIT", "900123456", "Bancolombia",
                        "1007", "SAVINGS", null, "12345678901", new BigDecimal("1250000.50"), "COP"),
                new PayoutFileLayout.Payment("Ana Pérez", "CC 1020304050", "Ana Pérez", "CC", "1020304050", "Bre-B", null, "BRE_B_KEY",
                        "PHONE", "3001234567", new BigDecimal("89900"), "COP"));
        return new FormatPreviewDto(PayoutFileLayout.render(layout, "LIQ-000123", LocalDate.now(clock), sample));
    }
}
