package com.essenza.draco.modules.marketplace.application.service;

import java.time.Clock;
import java.time.LocalDate;

import com.essenza.draco.modules.marketplace.application.dto.BillingDtos.AdjustmentRequest;
import com.essenza.draco.modules.marketplace.application.dto.BillingDtos.FeeRunDto;
import com.essenza.draco.modules.marketplace.application.dto.BillingDtos.SellerAccountDto;
import com.essenza.draco.modules.marketplace.application.dto.BillingDtos.SellerPaymentRequest;
import com.essenza.draco.modules.marketplace.application.port.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.port.CommissionStore;
import com.essenza.draco.modules.marketplace.application.port.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.port.SellerStore;
import com.essenza.draco.modules.marketplace.application.service.seller_account.AdjustSellerAccountService;
import com.essenza.draco.modules.marketplace.application.service.seller_account.GenerateSellerFeesService;
import com.essenza.draco.modules.marketplace.application.service.seller_account.GetSellerStatementService;
import com.essenza.draco.modules.marketplace.application.service.seller_account.RegisterSellerPaymentService;
import com.essenza.draco.modules.marketplace.application.service.seller_account.RegisterSellerSettlementService;
import com.essenza.draco.modules.marketplace.application.service.seller_account.SellerAccountSupport;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Estado de cuenta del vendedor con la plataforma: cargos (comisiones exigibles, mensualidades),
 * abonos (reversos, pagos recibidos) y ajustes con motivo.
 *
 * <p>Fachada de compatibilidad para las pruebas de integración: compone los servicios por
 * operación de {@code service.seller_account}. En producción los controladores usan las
 * interfaces de {@code input.seller_account}.</p>
 */
public class SellerAccountService {

    private final GetSellerStatementService statementService;
    private final RegisterSellerPaymentService paymentService;
    private final RegisterSellerSettlementService settlementService;
    private final AdjustSellerAccountService adjustService;
    private final GenerateSellerFeesService feesService;

    /** Para pruebas sin consignación. */
    public SellerAccountService(SellerStore sellers, SellerLedgerStore ledger, CommissionStore commissions,
                                AssignmentStore assignments, ActorProvider actors, Clock marketplaceClock) {
        this(sellers, ledger, commissions, assignments, actors, marketplaceClock, null);
    }

    public SellerAccountService(SellerStore sellers, SellerLedgerStore ledger, CommissionStore commissions,
                                AssignmentStore assignments, ActorProvider actors, Clock marketplaceClock,
                                ConsignmentService consignment) {
        SellerAccountSupport support = new SellerAccountSupport(sellers, ledger, assignments, marketplaceClock);
        this.statementService = new GetSellerStatementService(ledger, commissions, actors, marketplaceClock, support);
        this.paymentService = new RegisterSellerPaymentService(ledger, actors, support, statementService);
        this.settlementService = new RegisterSellerSettlementService(ledger, actors, support, statementService);
        this.adjustService = new AdjustSellerAccountService(ledger, actors, support, statementService);
        this.feesService = new GenerateSellerFeesService(ledger, assignments, actors, marketplaceClock, consignment);
    }

    public SellerAccountDto statement(long sellerId, LocalDate asOf) {
        return statementService.statement(sellerId, asOf);
    }

    /** Pago recibido del vendedor (transferencia, consignación…). Lo registra una persona. */
    public SellerAccountDto registerPayment(long sellerId, SellerPaymentRequest request) {
        return paymentService.registerPayment(sellerId, request);
    }

    /**
     * Liquidación: la tienda le paga al vendedor lo que le debe (ventas en consignación cobradas
     * por la tienda, menos comisiones y cargos). Solo hasta el saldo a favor del vendedor.
     */
    public SellerAccountDto registerSettlement(long sellerId, SellerPaymentRequest request) {
        return settlementService.registerSettlement(sellerId, request);
    }

    /** Ajuste manual con motivo: positivo suma a la deuda, negativo la reduce. */
    public SellerAccountDto adjust(long sellerId, AdjustmentRequest request) {
        return adjustService.adjust(sellerId, request);
    }

    /**
     * Mensualidades del ciclo para los vendedores externos de la empresa. Repetir no duplica:
     * un cobro por vendedor y ciclo.
     */
    public FeeRunDto generateFees(String cycleText) {
        return feesService.generateFees(cycleText);
    }
}
