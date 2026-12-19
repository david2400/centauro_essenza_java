package com.essenza.draco.modules.marketplace.application.service.seller_invoice;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.SellerInvoiceDtos.IssueRequest;
import com.essenza.draco.modules.marketplace.application.dto.SellerInvoiceDtos.IssueResultDto;
import com.essenza.draco.modules.marketplace.application.dto.SellerInvoiceDtos.PeriodPreviewDto;
import com.essenza.draco.modules.marketplace.application.dto.SellerInvoiceDtos.SellerPeriodDto;
import com.essenza.draco.modules.marketplace.application.input.seller_invoice.IssueSellerInvoicesUseCase;
import com.essenza.draco.modules.marketplace.application.port.SellerInvoiceStore.SellerParty;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.shared.common.billing.ServiceInvoicing;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/**
 * Emite la factura mensual de la plataforma a cada vendedor externo. Una factura vigente por
 * vendedor y periodo; repetir no duplica. Lo que la tienda recauda por cuenta del vendedor no se le
 * factura: esa venta la factura el vendedor al comprador (mandato).
 */
@Service
@Transactional
public class IssueSellerInvoicesService implements IssueSellerInvoicesUseCase {

    private final SellerInvoiceSupport support;
    private final ActorProvider actors;
    private final Clock clock;

    public IssueSellerInvoicesService(SellerInvoiceSupport support, ActorProvider actors, Clock marketplaceClock) {
        this.support = support;
        this.actors = actors;
        this.clock = marketplaceClock;
    }

    @Override
    public IssueResultDto issue(IssueRequest request) {
        RequestActor actor = actors.current().require(MarketplacePermissions.BILLING_MANAGE);
        MarketplaceRuleViolation.check(request != null, "Indica el periodo a facturar.");
        YearMonth period = SellerInvoiceSupport.period(request.period());
        MarketplaceRuleViolation.check(period.atEndOfMonth().isBefore(LocalDate.now(clock)),
                "Solo se facturan meses cerrados (el " + period + " aún no termina).");
        Set<Long> chosen = request.sellerIds() == null || request.sellerIds().isEmpty() ? null : new HashSet<>(request.sellerIds());
        PeriodPreviewDto before = support.preview(actor.companyId(), period);
        int issued = 0;
        int already = 0;
        int skipped = 0;
        List<String> errors = new ArrayList<>();
        Map<Long, SellerParty> parties = support.store.sellers(actor.companyId());
        for (SellerPeriodDto seller : before.sellers()) {
            if (chosen != null && !chosen.contains(seller.sellerId())) {
                continue;
            }
            if (seller.invoice() != null && !"VOIDED".equals(seller.invoice().status())) {
                already++;
                continue;
            }
            if (seller.total().signum() <= 0) {
                skipped++;
                continue;
            }
            if (!seller.missing().isEmpty()) {
                errors.add(seller.sellerName() + ": faltan " + String.join(", ", seller.missing()) + ".");
                continue;
            }
            SellerParty party = parties.get(seller.sellerId());
            ServiceInvoicing.Result result = support.invoicing.issue(new ServiceInvoicing.Request(SellerInvoiceSupport.SOURCE,
                    actor.companyId() + ":" + seller.sellerId() + ":" + period,
                    new ServiceInvoicing.Buyer(party.docType(), party.docNumber(), party.name(), party.email(), party.phone(),
                            party.address(), party.city()),
                    seller.concepts().stream().map(c -> new ServiceInvoicing.Line(c.code(), c.description(), c.total(), support.taxRateId)).toList(),
                    "Comisiones y cargos del marketplace " + period));
            support.store.link(actor.companyId(), seller.sellerId(), period.toString(), result.invoiceId(), result.number(), result.total(),
                    actor.userId(), actor.displayName(), clock.instant());
            if (result.created()) {
                issued++;
            } else {
                already++;
            }
        }
        return new IssueResultDto(period.toString(), issued, already, skipped, errors, support.preview(actor.companyId(), period));
    }
}
