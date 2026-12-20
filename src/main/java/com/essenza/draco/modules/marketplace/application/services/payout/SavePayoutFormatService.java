package com.essenza.draco.modules.marketplace.application.services.payout;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.FormatDto;
import com.essenza.draco.modules.marketplace.domain.dto.PayoutDtos.SaveFormatRequest;
import com.essenza.draco.modules.marketplace.application.input.payout.SavePayoutFormatUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutFileLayout;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Crea o edita un formato del archivo de pagos (id null = nuevo). */
@Service
@Transactional
public class SavePayoutFormatService implements SavePayoutFormatUseCase {

    private final PayoutSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public SavePayoutFormatService(PayoutSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    public FormatDto saveFormat(Long id, SaveFormatRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        MarketplaceRuleViolation.check(request != null, "Faltan los datos del formato.");
        MarketplaceRuleViolation.check(id == null || id != 0, "El formato genérico no se edita: crea uno nuevo.");
        String name = PayoutFormatSupport.blank(request.name());
        MarketplaceRuleViolation.check(name != null && name.length() <= 80, "Indica el nombre del formato (máximo 80 caracteres).");
        String ext = request.extension() == null ? "txt" : request.extension().trim().toLowerCase(Locale.ROOT);
        MarketplaceRuleViolation.check(PayoutFormatSupport.EXTENSIONS.contains(ext), "Extensión no válida: csv, txt, prn o dat.");
        String enc = request.encoding() == null ? "UTF-8" : request.encoding().trim();
        MarketplaceRuleViolation.check(PayoutFormatSupport.ENCODINGS.contains(enc), "Codificación no válida: UTF-8, ISO-8859-1 o windows-1252.");
        PayoutFileLayout.Layout layout = PayoutFormatSupport.toLayout(request.layout());
        PayoutFileLayout.check(layout);
        if (support.store.formatNameExists(name, id)) {
            throw new ConflictException("Ya existe un formato llamado " + name + ".");
        }
        String json = PayoutFormatSupport.json(request.layout());
        Instant now = clock.instant();
        long saved;
        if (id == null) {
            saved = support.store.insertFormat(name, ext, enc, json, actor.userId(), actor.displayName(), now);
        } else {
            PayoutStore.FormatRow current = support.store.format(id)
                    .orElseThrow(() -> new NotFoundException("No se encontró el formato " + id + "."));
            support.store.updateFormat(id, name, ext, enc, json, request.active() == null ? current.active() : request.active(), actor.userId(),
                    actor.displayName(), now);
            saved = id;
        }
        return support.store.format(saved).map(PayoutFormatSupport::formatDto).orElseThrow();
    }
}
