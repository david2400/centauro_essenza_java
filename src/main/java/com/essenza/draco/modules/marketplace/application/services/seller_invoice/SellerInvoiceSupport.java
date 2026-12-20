package com.essenza.draco.modules.marketplace.application.services.seller_invoice;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.domain.dto.SellerInvoiceDtos.ConceptDto;
import com.essenza.draco.modules.marketplace.domain.dto.SellerInvoiceDtos.InvoiceRefDto;
import com.essenza.draco.modules.marketplace.domain.dto.SellerInvoiceDtos.PeriodPreviewDto;
import com.essenza.draco.modules.marketplace.domain.dto.SellerInvoiceDtos.SellerPeriodDto;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerInvoiceStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerInvoiceStore.PeriodTotals;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerInvoiceStore.SellerParty;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.shared.common.billing.ServiceInvoicing;

/**
 * Armado compartido de la factura mensual a vendedores: comisiones del mes (netas de reversas),
 * mensualidad y almacenamiento del ciclo y cargos por reclamos, con el estado de lo ya emitido.
 */
@Service
public class SellerInvoiceSupport {

    static final String SOURCE = "MARKETPLACE_SELLER_FEES";

    final SellerInvoiceStore store;
    final ServiceInvoicing invoicing;
    final Clock clock;
    final Long taxRateId;

    @Autowired
    public SellerInvoiceSupport(SellerInvoiceStore store, ServiceInvoicing invoicing, Clock marketplaceClock,
                                @Value("${essenza.marketplace.invoicing.tax-rate-id:}") String taxRateId) {
        this(store, invoicing, marketplaceClock,
                taxRateId == null || taxRateId.isBlank() ? null : Long.valueOf(taxRateId.trim()), true);
    }

    /** Constructor crudo para las pruebas de integración. */
    public SellerInvoiceSupport(SellerInvoiceStore store, ServiceInvoicing invoicing, Clock marketplaceClock, Long taxRateId,
                                boolean parsed) {
        this(store, invoicing, marketplaceClock, taxRateId);
    }

    private SellerInvoiceSupport(SellerInvoiceStore store, ServiceInvoicing invoicing, Clock marketplaceClock, Long taxRateId) {
        this.store = store;
        this.invoicing = invoicing;
        this.clock = marketplaceClock;
        this.taxRateId = taxRateId;
    }

    public PeriodPreviewDto preview(long companyId, YearMonth period) {
        Map<Long, SellerParty> parties = store.sellers(companyId);
        Map<Long, PeriodTotals> totals = store.totals(companyId, period.atDay(1), period.atEndOfMonth(), period.toString());
        Map<Long, List<SellerInvoiceStore.IssuedRef>> issued = store.issued(companyId, period.toString());
        Map<Long, InvoiceRefDto> current = new java.util.HashMap<>();
        List<Long> ids = issued.values().stream().map(list -> list.get(0).invoiceId()).toList();
        Map<Long, ServiceInvoicing.Result> status = new java.util.HashMap<>();
        invoicing.status(ids).forEach(r -> status.put(r.invoiceId(), r));
        issued.forEach((sellerId, list) -> {
            SellerInvoiceStore.IssuedRef last = list.get(0);
            ServiceInvoicing.Result r = status.get(last.invoiceId());
            current.put(sellerId, new InvoiceRefDto(last.invoiceId(), r == null ? last.number() : r.number(),
                    r == null ? "PENDING" : r.status(), r == null ? last.total() : r.total(), r == null ? null : r.detail(), last.createdAt()));
        });
        List<SellerPeriodDto> sellers = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        int toInvoice = 0;
        int invoiced = 0;
        for (SellerParty party : parties.values()) {
            PeriodTotals t = totals.get(party.id());
            InvoiceRefDto invoice = current.get(party.id());
            if (t == null && invoice == null) {
                continue;
            }
            List<ConceptDto> concepts = t == null ? List.of() : concepts(t, period);
            BigDecimal sellerTotal = concepts.stream().map(ConceptDto::total).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal collected = t == null ? BigDecimal.ZERO : t.collected();
            if (sellerTotal.signum() <= 0 && invoice == null && collected.signum() == 0) {
                continue;
            }
            List<String> missing = missing(party);
            sellers.add(new SellerPeriodDto(party.id(), party.name(), party.docType() + " " + party.docNumber(), concepts, sellerTotal,
                    collected, invoice, missing));
            total = total.add(sellerTotal);
            if (invoice != null && !"VOIDED".equals(invoice.status())) {
                invoiced++;
            } else if (sellerTotal.signum() > 0) {
                toInvoice++;
            }
        }
        return new PeriodPreviewDto(period.toString(), period.atEndOfMonth().isBefore(LocalDate.now(clock)), total, toInvoice, invoiced,
                sellers);
    }

    static List<ConceptDto> concepts(PeriodTotals t, YearMonth period) {
        List<ConceptDto> concepts = new ArrayList<>();
        if (t.commissions().signum() > 0) {
            concepts.add(new ConceptDto("COMMISSIONS", "Comisiones por ventas en el marketplace " + period + " (" + t.commissionCount()
                    + (t.commissionCount() == 1 ? " venta)" : " ventas)"), t.commissions()));
        }
        if (t.monthlyFee().signum() > 0) {
            concepts.add(new ConceptDto("MONTHLY_FEE", "Mensualidad del plan comercial " + period, t.monthlyFee()));
        }
        if (t.storage().signum() > 0) {
            concepts.add(new ConceptDto("STORAGE", "Almacenamiento de mercancía en consignación " + period, t.storage()));
        }
        if (t.disputes().signum() > 0) {
            concepts.add(new ConceptDto("DISPUTES", "Cargos por reclamos resueltos a favor del comprador " + period, t.disputes()));
        }
        return concepts;
    }

    static List<String> missing(SellerParty party) {
        List<String> missing = new ArrayList<>();
        if (party.docNumber() == null || party.docNumber().isBlank()) {
            missing.add("documento");
        }
        if (party.name() == null || party.name().isBlank()) {
            missing.add("razón social");
        }
        if (party.email() == null || party.email().isBlank()) {
            missing.add("correo (para enviarle la factura)");
        }
        return missing;
    }

    static YearMonth period(String text) {
        if (text == null || text.isBlank()) {
            throw new MarketplaceRuleViolation("Indica el periodo (AAAA-MM).");
        }
        try {
            return YearMonth.parse(text.trim());
        } catch (DateTimeParseException ex) {
            throw new MarketplaceRuleViolation("Periodo no válido: " + text + " (AAAA-MM).");
        }
    }
}
