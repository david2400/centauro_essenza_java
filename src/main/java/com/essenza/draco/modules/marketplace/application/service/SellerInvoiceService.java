package com.essenza.draco.modules.marketplace.application.service;

import java.time.Clock;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.dto.SellerInvoiceDtos.IssueRequest;
import com.essenza.draco.modules.marketplace.application.dto.SellerInvoiceDtos.IssueResultDto;
import com.essenza.draco.modules.marketplace.application.dto.SellerInvoiceDtos.PeriodPreviewDto;
import com.essenza.draco.modules.marketplace.application.port.SellerInvoiceStore;
import com.essenza.draco.modules.marketplace.application.service.seller_invoice.IssueSellerInvoicesService;
import com.essenza.draco.modules.marketplace.application.service.seller_invoice.PreviewSellerInvoicesService;
import com.essenza.draco.modules.marketplace.application.service.seller_invoice.SellerInvoiceSupport;
import com.essenza.draco.shared.common.billing.ServiceInvoicing;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Fachada de la factura mensual a vendedores: delega cada operación en su servicio especializado.
 * El constructor crudo compone los servicios internamente para las pruebas de integración; en
 * producción Spring inyecta los servicios por operación.
 */
@Service
public class SellerInvoiceService {

    private final PreviewSellerInvoicesService previewService;
    private final IssueSellerInvoicesService issueService;

    @Autowired
    public SellerInvoiceService(PreviewSellerInvoicesService previewService, IssueSellerInvoicesService issueService) {
        this.previewService = previewService;
        this.issueService = issueService;
    }

    /** Constructor crudo para las pruebas de integración: compone los servicios sin transacciones. */
    public SellerInvoiceService(SellerInvoiceStore store, ServiceInvoicing invoicing, ActorProvider actors, Clock marketplaceClock,
                                @Value("${essenza.marketplace.invoicing.tax-rate-id:}") String taxRateId) {
        Long parsed = taxRateId == null || taxRateId.isBlank() ? null : Long.valueOf(taxRateId.trim());
        SellerInvoiceSupport support = new SellerInvoiceSupport(store, invoicing, marketplaceClock, parsed, true);
        this.previewService = new PreviewSellerInvoicesService(support, actors);
        this.issueService = new IssueSellerInvoicesService(support, actors, marketplaceClock);
    }

    public PeriodPreviewDto preview(String periodText) {
        return previewService.preview(periodText);
    }

    public IssueResultDto issue(IssueRequest request) {
        return issueService.issue(request);
    }
}
