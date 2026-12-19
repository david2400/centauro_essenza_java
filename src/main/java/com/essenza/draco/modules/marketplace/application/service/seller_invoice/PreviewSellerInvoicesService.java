package com.essenza.draco.modules.marketplace.application.service.seller_invoice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.application.dto.SellerInvoiceDtos.PeriodPreviewDto;
import com.essenza.draco.modules.marketplace.application.input.seller_invoice.PreviewSellerInvoicesUseCase;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Vista previa del periodo: qué se facturaría a cada vendedor y qué falta. */
@Service
public class PreviewSellerInvoicesService implements PreviewSellerInvoicesUseCase {

    private final SellerInvoiceSupport support;
    private final ActorProvider actors;

    public PreviewSellerInvoicesService(SellerInvoiceSupport support, ActorProvider actors) {
        this.support = support;
        this.actors = actors;
    }

    @Override
    @Transactional(readOnly = true)
    public PeriodPreviewDto preview(String periodText) {
        RequestActor actor = actors.current().requireAny(MarketplacePermissions.BILLING_VIEW, MarketplacePermissions.BILLING_MANAGE);
        return support.preview(actor.companyId(), SellerInvoiceSupport.period(periodText));
    }
}
