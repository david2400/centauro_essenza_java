package com.essenza.draco.modules.marketplace.application.input.seller_invoice;

import com.essenza.draco.modules.marketplace.application.dto.SellerInvoiceDtos.IssueRequest;
import com.essenza.draco.modules.marketplace.application.dto.SellerInvoiceDtos.IssueResultDto;

/** Emite las facturas del periodo a los vendedores elegidos (o a todos los que deban). */
public interface IssueSellerInvoicesUseCase {

    IssueResultDto issue(IssueRequest request);
}
