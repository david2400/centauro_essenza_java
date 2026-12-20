package com.essenza.draco.modules.marketplace;

import java.time.Clock;

import org.springframework.transaction.support.TransactionOperations;

import com.essenza.draco.modules.marketplace.application.input.assignment.AssignPlanUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.AdjustConsignmentStockUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.CalculateConsignmentUnitDaysUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.FindConsignmentAvailableUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.GetConsignmentDocumentUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.GetConsignmentStatsUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.ListConsignmentSellerOptionsUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.ListConsignmentWarehouseOptionsUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.ReceiveConsignmentReturnUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.RecordConsignmentSaleUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.ReverseConsignmentSaleUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.SaveConsignmentDocumentUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.SearchConsignmentDocumentsUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.SearchConsignmentMovementsUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.SearchConsignmentStockUseCase;
import com.essenza.draco.modules.marketplace.application.input.dispute.CancelDisputeUseCase;
import com.essenza.draco.modules.marketplace.application.input.dispute.FindOrderDisputeUseCase;
import com.essenza.draco.modules.marketplace.application.input.dispute.GetDisputeStatsUseCase;
import com.essenza.draco.modules.marketplace.application.input.dispute.GetDisputeUseCase;
import com.essenza.draco.modules.marketplace.application.input.dispute.OpenDisputeUseCase;
import com.essenza.draco.modules.marketplace.application.input.dispute.ResolveDisputeUseCase;
import com.essenza.draco.modules.marketplace.application.input.dispute.RespondDisputeUseCase;
import com.essenza.draco.modules.marketplace.application.input.dispute.SearchDisputesUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer.CreateOfferUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer.GetOfferStatsUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer.GetOfferUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer.ListOfferEventsUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer.SearchOffersUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer.TransitionOfferUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer.UpdateOfferUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller.CreateSellerUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller.GetSellerStatsUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller.GetSellerUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller.ListSellerEventsUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller.LookupSellersUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller.SearchSellersUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller.TransitionSellerUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller.UpdateSellerUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_document.DownloadSellerDocumentUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_document.ListSellerDocumentsUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_document.ReviewSellerDocumentUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_document.UploadSellerDocumentUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.CancelPayoutBatchUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.CreateBankUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.CreatePayoutBatchUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.ExportPayoutCsvUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.ExportPayoutFileUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.GetPayoutBatchUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.GetSellerBankAccountUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.ListBanksUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.ListPayoutDispatchProblemsUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.ListPayoutFormatsUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.PayAllPayoutItemsUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.PayPayoutItemUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.PreviewPayoutFormatUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.PreviewPayoutsUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.RejectPayoutItemUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.SavePayoutFormatUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.SaveSellerBankAccountUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.SearchPayoutBatchesUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout.UpdateBankUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout_dispatch.DispatchPayoutBatchUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout_dispatch.HandlePayoutProviderEventUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout_dispatch.ListProviderBanksUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout_dispatch.MatchProviderBanksUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout_dispatch.SyncAllPayoutBatchesUseCase;
import com.essenza.draco.modules.marketplace.application.input.payout_dispatch.SyncPayoutBatchUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_invoice.IssueSellerInvoicesUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_invoice.PreviewSellerInvoicesUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_proceeds.RecordProceedsSaleUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_proceeds.RefundSellerProceedsUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_proceeds.ReverseProceedsSaleUseCase;
import com.essenza.draco.modules.marketplace.application.input.assignment.CancelPlanAssignmentUseCase;
import com.essenza.draco.modules.marketplace.application.input.assignment.ListSellerAssignmentsUseCase;
import com.essenza.draco.modules.marketplace.application.input.commission.AccrueCommissionUseCase;
import com.essenza.draco.modules.marketplace.application.input.commission.AccrueDueCommissionsUseCase;
import com.essenza.draco.modules.marketplace.application.input.commission.FindDueCommissionsUseCase;
import com.essenza.draco.modules.marketplace.application.input.commission.GetBillingSummaryUseCase;
import com.essenza.draco.modules.marketplace.application.input.commission.RecalculateCommissionUseCase;
import com.essenza.draco.modules.marketplace.application.input.commission.RecordSaleChangeUseCase;
import com.essenza.draco.modules.marketplace.application.input.commission.RefundCommissionUseCase;
import com.essenza.draco.modules.marketplace.application.input.commission.SearchCommissionsUseCase;
import com.essenza.draco.modules.marketplace.application.input.plan.CreatePlanUseCase;
import com.essenza.draco.modules.marketplace.application.input.plan.CreatePlanVersionUseCase;
import com.essenza.draco.modules.marketplace.application.input.plan.FindAssignablePlansUseCase;
import com.essenza.draco.modules.marketplace.application.input.plan.GetPlanUseCase;
import com.essenza.draco.modules.marketplace.application.input.plan.ListPlanEventsUseCase;
import com.essenza.draco.modules.marketplace.application.input.plan.PublishPlanUseCase;
import com.essenza.draco.modules.marketplace.application.input.plan.RetirePlanUseCase;
import com.essenza.draco.modules.marketplace.application.input.plan.SearchPlansUseCase;
import com.essenza.draco.modules.marketplace.application.input.plan.SimulatePlanUseCase;
import com.essenza.draco.modules.marketplace.application.input.plan.UpdatePlanUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_account.AdjustSellerAccountUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_account.GenerateSellerFeesUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_account.GetSellerStatementUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_account.RegisterSellerPaymentUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_account.RegisterSellerSettlementUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore;
import com.essenza.draco.modules.marketplace.application.output.repository.ConsignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.DisputeStore;
import com.essenza.draco.modules.marketplace.application.output.storage.DocumentStorage;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferSaleStore;
import com.essenza.draco.modules.marketplace.application.output.payout.PayoutDispatcher;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerInvoiceStore;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferStore;
import com.essenza.draco.modules.marketplace.application.output.repository.PlanStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.modules.marketplace.application.services.consignment.AdjustConsignmentStockService;
import com.essenza.draco.modules.marketplace.application.services.consignment.CalculateConsignmentUnitDaysService;
import com.essenza.draco.modules.marketplace.application.services.consignment.ConsignmentSupport;
import com.essenza.draco.modules.marketplace.application.services.consignment.FindConsignmentAvailableService;
import com.essenza.draco.modules.marketplace.application.services.consignment.GetConsignmentDocumentService;
import com.essenza.draco.modules.marketplace.application.services.consignment.GetConsignmentStatsService;
import com.essenza.draco.modules.marketplace.application.services.consignment.ListConsignmentSellerOptionsService;
import com.essenza.draco.modules.marketplace.application.services.consignment.ListConsignmentWarehouseOptionsService;
import com.essenza.draco.modules.marketplace.application.services.consignment.ReceiveConsignmentReturnService;
import com.essenza.draco.modules.marketplace.application.services.consignment.RecordConsignmentSaleService;
import com.essenza.draco.modules.marketplace.application.services.consignment.ReverseConsignmentSaleService;
import com.essenza.draco.modules.marketplace.application.services.consignment.SaveConsignmentDocumentService;
import com.essenza.draco.modules.marketplace.application.services.consignment.SearchConsignmentDocumentsService;
import com.essenza.draco.modules.marketplace.application.services.consignment.SearchConsignmentMovementsService;
import com.essenza.draco.modules.marketplace.application.services.consignment.SearchConsignmentStockService;
import com.essenza.draco.modules.marketplace.application.services.dispute.CancelDisputeService;
import com.essenza.draco.modules.marketplace.application.services.dispute.DisputeSupport;
import com.essenza.draco.modules.marketplace.application.services.dispute.FindOrderDisputeService;
import com.essenza.draco.modules.marketplace.application.services.dispute.GetDisputeService;
import com.essenza.draco.modules.marketplace.application.services.dispute.GetDisputeStatsService;
import com.essenza.draco.modules.marketplace.application.services.dispute.OpenDisputeService;
import com.essenza.draco.modules.marketplace.application.services.dispute.ResolveDisputeService;
import com.essenza.draco.modules.marketplace.application.services.dispute.RespondDisputeService;
import com.essenza.draco.modules.marketplace.application.services.dispute.SearchDisputesService;
import com.essenza.draco.modules.marketplace.application.services.offer.CreateOfferService;
import com.essenza.draco.modules.marketplace.application.services.offer.GetOfferService;
import com.essenza.draco.modules.marketplace.application.services.offer.GetOfferStatsService;
import com.essenza.draco.modules.marketplace.application.services.offer.ListOfferEventsService;
import com.essenza.draco.modules.marketplace.application.services.offer.OfferSupport;
import com.essenza.draco.modules.marketplace.application.services.offer.SearchOffersService;
import com.essenza.draco.modules.marketplace.application.services.offer.TransitionOfferService;
import com.essenza.draco.modules.marketplace.application.services.offer.UpdateOfferService;
import com.essenza.draco.modules.marketplace.application.services.offer_stock.CommitOfferOrderService;
import com.essenza.draco.modules.marketplace.application.services.offer_stock.FindOfferReservationsService;
import com.essenza.draco.modules.marketplace.application.services.offer_stock.FindOwnSellerService;
import com.essenza.draco.modules.marketplace.application.services.offer_stock.FindSaleOffersService;
import com.essenza.draco.modules.marketplace.application.services.offer_stock.LockOfferForSaleService;
import com.essenza.draco.modules.marketplace.application.services.offer_stock.OfferStockService;
import com.essenza.draco.modules.marketplace.application.services.offer_stock.OfferStockSupport;
import com.essenza.draco.modules.marketplace.application.services.offer_stock.ReleaseOfferOrderService;
import com.essenza.draco.modules.marketplace.application.services.offer_stock.ReserveOfferLineService;
import com.essenza.draco.modules.marketplace.application.services.offer_stock.RestockOfferOrderService;
import com.essenza.draco.modules.marketplace.application.services.seller.CreateSellerService;
import com.essenza.draco.modules.marketplace.application.services.seller.GetSellerService;
import com.essenza.draco.modules.marketplace.application.services.seller.GetSellerStatsService;
import com.essenza.draco.modules.marketplace.application.services.seller.ListSellerEventsService;
import com.essenza.draco.modules.marketplace.application.services.seller.LookupSellersService;
import com.essenza.draco.modules.marketplace.application.services.seller.SearchSellersService;
import com.essenza.draco.modules.marketplace.application.services.seller.SellerSupport;
import com.essenza.draco.modules.marketplace.application.services.seller.TransitionSellerService;
import com.essenza.draco.modules.marketplace.application.services.seller.UpdateSellerService;
import com.essenza.draco.modules.marketplace.application.services.seller_document.DownloadSellerDocumentService;
import com.essenza.draco.modules.marketplace.application.services.seller_document.ListSellerDocumentsService;
import com.essenza.draco.modules.marketplace.application.services.seller_document.ReviewSellerDocumentService;
import com.essenza.draco.modules.marketplace.application.services.seller_document.SellerDocumentSupport;
import com.essenza.draco.modules.marketplace.application.services.seller_document.UploadSellerDocumentService;
import com.essenza.draco.modules.marketplace.application.services.payout.CancelPayoutBatchService;
import com.essenza.draco.modules.marketplace.application.services.payout.CreateBankService;
import com.essenza.draco.modules.marketplace.application.services.payout.CreatePayoutBatchService;
import com.essenza.draco.modules.marketplace.application.services.payout.ExportPayoutCsvService;
import com.essenza.draco.modules.marketplace.application.services.payout.ExportPayoutFileService;
import com.essenza.draco.modules.marketplace.application.services.payout.GetPayoutBatchService;
import com.essenza.draco.modules.marketplace.application.services.payout.GetSellerBankAccountService;
import com.essenza.draco.modules.marketplace.application.services.payout.ListBanksService;
import com.essenza.draco.modules.marketplace.application.services.payout.ListPayoutDispatchProblemsService;
import com.essenza.draco.modules.marketplace.application.services.payout.ListPayoutFormatsService;
import com.essenza.draco.modules.marketplace.application.services.payout.PayAllPayoutItemsService;
import com.essenza.draco.modules.marketplace.application.services.payout.PayPayoutItemService;
import com.essenza.draco.modules.marketplace.application.services.payout.PayoutSupport;
import com.essenza.draco.modules.marketplace.application.services.payout.PreviewPayoutFormatService;
import com.essenza.draco.modules.marketplace.application.services.payout.PreviewPayoutsService;
import com.essenza.draco.modules.marketplace.application.services.payout.RejectPayoutItemService;
import com.essenza.draco.modules.marketplace.application.services.payout.SavePayoutFormatService;
import com.essenza.draco.modules.marketplace.application.services.payout.SaveSellerBankAccountService;
import com.essenza.draco.modules.marketplace.application.services.payout.SearchPayoutBatchesService;
import com.essenza.draco.modules.marketplace.application.services.payout.UpdateBankService;
import com.essenza.draco.modules.marketplace.application.services.payout_dispatch.DispatchPayoutBatchService;
import com.essenza.draco.modules.marketplace.application.services.payout_dispatch.HandlePayoutProviderEventService;
import com.essenza.draco.modules.marketplace.application.services.payout_dispatch.ListProviderBanksService;
import com.essenza.draco.modules.marketplace.application.services.payout_dispatch.MatchProviderBanksService;
import com.essenza.draco.modules.marketplace.application.services.payout_dispatch.PayoutDispatchSupport;
import com.essenza.draco.modules.marketplace.application.services.payout_dispatch.SyncAllPayoutBatchesService;
import com.essenza.draco.modules.marketplace.application.services.payout_dispatch.SyncPayoutBatchService;
import com.essenza.draco.modules.marketplace.application.services.seller_invoice.IssueSellerInvoicesService;
import com.essenza.draco.modules.marketplace.application.services.seller_invoice.PreviewSellerInvoicesService;
import com.essenza.draco.modules.marketplace.application.services.seller_invoice.SellerInvoiceSupport;
import com.essenza.draco.modules.marketplace.application.services.seller_proceeds.ProceedsSupport;
import com.essenza.draco.modules.marketplace.application.services.seller_proceeds.RecordProceedsSaleService;
import com.essenza.draco.modules.marketplace.application.services.seller_proceeds.RefundProceedsService;
import com.essenza.draco.modules.marketplace.application.services.seller_proceeds.ReverseProceedsSaleService;
import com.essenza.draco.shared.common.billing.ServiceInvoicing;
import com.essenza.draco.shared.common.marketplace.OfferStock;
import com.essenza.draco.shared.common.catalog.SkuPricing;
import com.essenza.draco.modules.marketplace.application.services.assignment.AssignPlanService;
import com.essenza.draco.modules.marketplace.application.services.assignment.AssignmentSupport;
import com.essenza.draco.modules.marketplace.application.services.assignment.CancelPlanAssignmentService;
import com.essenza.draco.modules.marketplace.application.services.assignment.ListSellerAssignmentsService;
import com.essenza.draco.modules.marketplace.application.services.commission.AccrueCommissionService;
import com.essenza.draco.modules.marketplace.application.services.commission.AccrueDueCommissionsService;
import com.essenza.draco.modules.marketplace.application.services.commission.CommissionSupport;
import com.essenza.draco.modules.marketplace.application.services.commission.FindDueCommissionsService;
import com.essenza.draco.modules.marketplace.application.services.commission.GetBillingSummaryService;
import com.essenza.draco.modules.marketplace.application.services.commission.RecalculateCommissionService;
import com.essenza.draco.modules.marketplace.application.services.commission.RecordCommissionRefundService;
import com.essenza.draco.modules.marketplace.application.services.commission.RecordSaleChangeService;
import com.essenza.draco.modules.marketplace.application.services.commission.SearchCommissionsService;
import com.essenza.draco.modules.marketplace.application.services.plan.CreatePlanService;
import com.essenza.draco.modules.marketplace.application.services.plan.CreatePlanVersionService;
import com.essenza.draco.modules.marketplace.application.services.plan.FindAssignablePlansService;
import com.essenza.draco.modules.marketplace.application.services.plan.GetPlanService;
import com.essenza.draco.modules.marketplace.application.services.plan.ListPlanEventsService;
import com.essenza.draco.modules.marketplace.application.services.plan.PlanSupport;
import com.essenza.draco.modules.marketplace.application.services.plan.PublishPlanService;
import com.essenza.draco.modules.marketplace.application.services.plan.RetirePlanService;
import com.essenza.draco.modules.marketplace.application.services.plan.SearchPlansService;
import com.essenza.draco.modules.marketplace.application.services.plan.SimulatePlanService;
import com.essenza.draco.modules.marketplace.application.services.plan.UpdatePlanService;
import com.essenza.draco.modules.marketplace.application.services.seller_account.AdjustSellerAccountService;
import com.essenza.draco.modules.marketplace.application.services.seller_account.GenerateSellerFeesService;
import com.essenza.draco.modules.marketplace.application.services.seller_account.GetSellerStatementService;
import com.essenza.draco.modules.marketplace.application.services.seller_account.RegisterSellerPaymentService;
import com.essenza.draco.modules.marketplace.application.services.seller_account.RegisterSellerSettlementService;
import com.essenza.draco.modules.marketplace.application.services.seller_account.SellerAccountSupport;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Cableado de los servicios por operación para las pruebas de integración, sin Spring ni transacciones:
 * el equivalente de lo que Spring arma en producción, tipado por los puertos de entrada.
 */
public final class MpTestServices {

    private MpTestServices() {
    }

    /** Comisiones de marketplace. */
    public static final class Commissions {
        public final RecordSaleChangeUseCase saleChanges;
        public final RefundCommissionUseCase refunds;
        public final FindDueCommissionsUseCase dueCommissions;
        public final AccrueCommissionUseCase accrual;
        public final AccrueDueCommissionsUseCase accrueDue;
        public final RecalculateCommissionUseCase recalculator;
        public final SearchCommissionsUseCase searcher;
        public final GetBillingSummaryUseCase summarizer;

        Commissions(CommissionStore commissions, SellerLedgerStore ledger, AssignmentStore assignments,
                    ActorProvider actors, Clock clock) {
            CommissionSupport support = new CommissionSupport(commissions, ledger, assignments, clock);
            this.saleChanges = new RecordSaleChangeService(commissions, clock, support);
            this.refunds = new RecordCommissionRefundService(commissions, assignments, support);
            this.dueCommissions = new FindDueCommissionsService(commissions, clock);
            AccrueCommissionService accrualService = new AccrueCommissionService(commissions, clock, support);
            this.accrual = accrualService;
            this.accrueDue = new AccrueDueCommissionsService(commissions, actors, clock, accrualService);
            this.recalculator = new RecalculateCommissionService(commissions, assignments, actors, clock, support);
            this.searcher = new SearchCommissionsService(commissions, actors);
            this.summarizer = new GetBillingSummaryService(commissions, ledger, actors);
        }
    }

    public static Commissions commissions(CommissionStore commissions, SellerLedgerStore ledger,
                                          AssignmentStore assignments, ActorProvider actors, Clock clock) {
        return new Commissions(commissions, ledger, assignments, actors, clock);
    }

    /** Cuenta corriente del vendedor. */
    public static final class SellerAccounts {
        public final GetSellerStatementUseCase statement;
        public final RegisterSellerPaymentUseCase payments;
        public final RegisterSellerSettlementUseCase settlements;
        public final AdjustSellerAccountUseCase adjustments;
        public final GenerateSellerFeesUseCase fees;

        SellerAccounts(SellerStore sellers, SellerLedgerStore ledger, CommissionStore commissions,
                       AssignmentStore assignments, ActorProvider actors, Clock clock,
                       CalculateConsignmentUnitDaysUseCase consignmentUnitDays) {
            SellerAccountSupport support = new SellerAccountSupport(sellers, ledger, assignments, clock);
            GetSellerStatementService statementService = new GetSellerStatementService(ledger, commissions, actors, clock,
                    support);
            this.statement = statementService;
            this.payments = new RegisterSellerPaymentService(ledger, actors, support, statementService);
            this.settlements = new RegisterSellerSettlementService(ledger, actors, support, statementService);
            this.adjustments = new AdjustSellerAccountService(ledger, actors, support, statementService);
            this.fees = new GenerateSellerFeesService(ledger, assignments, actors, clock, consignmentUnitDays);
        }
    }

    public static SellerAccounts sellerAccounts(SellerStore sellers, SellerLedgerStore ledger, CommissionStore commissions,
                                                AssignmentStore assignments, ActorProvider actors, Clock clock) {
        return new SellerAccounts(sellers, ledger, commissions, assignments, actors, clock, null);
    }

    public static SellerAccounts sellerAccounts(SellerStore sellers, SellerLedgerStore ledger, CommissionStore commissions,
                                                AssignmentStore assignments, ActorProvider actors, Clock clock,
                                                CalculateConsignmentUnitDaysUseCase consignmentUnitDays) {
        return new SellerAccounts(sellers, ledger, commissions, assignments, actors, clock, consignmentUnitDays);
    }

    /** Planes de comisión. */
    public static final class Plans {
        public final SearchPlansUseCase search;
        public final FindAssignablePlansUseCase assignable;
        public final GetPlanUseCase get;
        public final ListPlanEventsUseCase events;
        public final CreatePlanUseCase create;
        public final UpdatePlanUseCase update;
        public final PublishPlanUseCase publish;
        public final CreatePlanVersionUseCase newVersion;
        public final RetirePlanUseCase retire;
        public final SimulatePlanUseCase simulate;

        Plans(PlanStore plans, AssignmentStore assignments, ActorProvider actors, Clock clock) {
            PlanSupport support = new PlanSupport(plans, assignments, clock);
            this.search = new SearchPlansService(support, actors);
            this.assignable = new FindAssignablePlansService(support, actors);
            this.get = new GetPlanService(support, actors);
            this.events = new ListPlanEventsService(support, actors);
            this.create = new CreatePlanService(support, actors, clock);
            this.update = new UpdatePlanService(support, actors, clock);
            this.publish = new PublishPlanService(support, actors, clock);
            this.newVersion = new CreatePlanVersionService(support, actors, clock);
            this.retire = new RetirePlanService(support, actors, clock);
            this.simulate = new SimulatePlanService(support, actors);
        }
    }

    public static Plans plans(PlanStore plans, AssignmentStore assignments, ActorProvider actors, Clock clock) {
        return new Plans(plans, assignments, actors, clock);
    }

    /** Asignaciones de plan a vendedores. */
    public static final class Assignments {
        public final ListSellerAssignmentsUseCase list;
        public final AssignPlanUseCase assign;
        public final CancelPlanAssignmentUseCase cancel;

        Assignments(SellerStore sellers, PlanStore plans, AssignmentStore assignments, ActorProvider actors, Clock clock) {
            AssignmentSupport support = new AssignmentSupport(sellers, clock);
            this.list = new ListSellerAssignmentsService(assignments, actors, support);
            this.assign = new AssignPlanService(sellers, plans, assignments, actors, support);
            this.cancel = new CancelPlanAssignmentService(sellers, assignments, actors, support);
        }
    }

    public static Assignments assignments(SellerStore sellers, PlanStore plans, AssignmentStore assignments,
                                          ActorProvider actors, Clock clock) {
        return new Assignments(sellers, plans, assignments, actors, clock);
    }

    /** Vendedores. */
    public static final class Sellers {
        public final SearchSellersUseCase search;
        public final LookupSellersUseCase lookup;
        public final GetSellerStatsUseCase stats;
        public final GetSellerUseCase get;
        public final ListSellerEventsUseCase events;
        public final CreateSellerUseCase create;
        public final UpdateSellerUseCase update;
        public final TransitionSellerUseCase transition;

        Sellers(SellerStore sellers, AssignmentStore assignments, ActorProvider actors, Clock clock) {
            SellerSupport support = new SellerSupport(sellers, assignments, clock);
            this.search = new SearchSellersService(sellers, assignments, actors, support);
            this.lookup = new LookupSellersService(sellers, actors);
            this.stats = new GetSellerStatsService(sellers, actors);
            this.get = new GetSellerService(actors, support);
            this.events = new ListSellerEventsService(sellers, actors, support);
            this.create = new CreateSellerService(sellers, actors, support);
            this.update = new UpdateSellerService(sellers, actors, support);
            this.transition = new TransitionSellerService(sellers, actors, support);
        }
    }

    public static Sellers sellers(SellerStore sellers, AssignmentStore assignments, ActorProvider actors, Clock clock) {
        return new Sellers(sellers, assignments, actors, clock);
    }

    /** Documentos de los vendedores. */
    public static final class SellerDocuments {
        public final ListSellerDocumentsUseCase list;
        public final UploadSellerDocumentUseCase upload;
        public final ReviewSellerDocumentUseCase review;
        public final DownloadSellerDocumentUseCase download;

        SellerDocuments(SellerStore sellers, DocumentStorage storage, ActorProvider actors, Clock clock) {
            SellerDocumentSupport support = new SellerDocumentSupport(sellers);
            this.list = new ListSellerDocumentsService(sellers, actors, support);
            this.upload = new UploadSellerDocumentService(sellers, storage, actors, clock, support);
            this.review = new ReviewSellerDocumentService(sellers, actors, clock, support);
            this.download = new DownloadSellerDocumentService(sellers, storage, actors, clock, support);
        }
    }

    public static SellerDocuments sellerDocuments(SellerStore sellers, DocumentStorage storage, ActorProvider actors,
                                                  Clock clock) {
        return new SellerDocuments(sellers, storage, actors, clock);
    }

    /** Ofertas. */
    public static final class Offers {
        public final SearchOffersUseCase search;
        public final GetOfferStatsUseCase stats;
        public final GetOfferUseCase get;
        public final ListOfferEventsUseCase events;
        public final CreateOfferUseCase create;
        public final UpdateOfferUseCase update;
        public final TransitionOfferUseCase transition;

        Offers(OfferStore offers, SellerStore sellers, SkuPricing skus, ActorProvider actors, Clock clock,
               String catalogCurrency, boolean fourEyes, FindConsignmentAvailableUseCase consignmentAvailable) {
            OfferSupport support = new OfferSupport(offers, skus, clock, catalogCurrency, fourEyes, consignmentAvailable);
            this.search = new SearchOffersService(offers, actors);
            this.stats = new GetOfferStatsService(offers, actors);
            this.get = new GetOfferService(actors, support);
            this.events = new ListOfferEventsService(offers, actors, support);
            this.create = new CreateOfferService(offers, sellers, actors, support);
            this.update = new UpdateOfferService(offers, actors, support);
            this.transition = new TransitionOfferService(offers, actors, support);
        }
    }

    public static Offers offers(OfferStore offers, SellerStore sellers, SkuPricing skus, ActorProvider actors, Clock clock,
                                String catalogCurrency, boolean fourEyes) {
        return new Offers(offers, sellers, skus, actors, clock, catalogCurrency, fourEyes, null);
    }

    public static Offers offers(OfferStore offers, SellerStore sellers, SkuPricing skus, ActorProvider actors, Clock clock,
                                String catalogCurrency, boolean fourEyes,
                                FindConsignmentAvailableUseCase consignmentAvailable) {
        return new Offers(offers, sellers, skus, actors, clock, catalogCurrency, fourEyes, consignmentAvailable);
    }

    /**
     * Stock de ofertas tal como lo consume ventas: el adaptador del SPI compartido, cableado con los servicios
     * por operación. Los efectos en consignación y abonos son opcionales (nulos cuando no aplican).
     */
    public static OfferStock offerStock(OfferSaleStore store, Clock clock, RecordConsignmentSaleUseCase consignmentSales,
                                        ReverseConsignmentSaleUseCase consignmentReversals,
                                        RecordProceedsSaleUseCase proceedsSales,
                                        ReverseProceedsSaleUseCase proceedsReversals) {
        OfferStockSupport support = new OfferStockSupport(store, clock, consignmentSales, consignmentReversals,
                proceedsSales, proceedsReversals);
        LockOfferForSaleService lockForSale = new LockOfferForSaleService(store);
        return new OfferStockService(lockForSale, new FindSaleOffersService(store), new FindOwnSellerService(store),
                new ReserveOfferLineService(store, clock, lockForSale), new CommitOfferOrderService(support),
                new ReleaseOfferOrderService(support), new RestockOfferOrderService(support),
                new FindOfferReservationsService(store));
    }

    public static OfferStock offerStock(OfferSaleStore store, Clock clock) {
        return offerStock(store, clock, null, null, null, null);
    }

    /** Consignación. */
    public static final class Consignments {
        public final SaveConsignmentDocumentUseCase saveDocument;
        public final AdjustConsignmentStockUseCase adjust;
        public final FindConsignmentAvailableUseCase available;
        public final RecordConsignmentSaleUseCase sales;
        public final ReverseConsignmentSaleUseCase saleReversals;
        public final ReceiveConsignmentReturnUseCase returns;
        public final CalculateConsignmentUnitDaysUseCase unitDays;
        public final SearchConsignmentStockUseCase stock;
        public final GetConsignmentStatsUseCase stats;
        public final SearchConsignmentMovementsUseCase movements;
        public final SearchConsignmentDocumentsUseCase documents;
        public final GetConsignmentDocumentUseCase document;
        public final ListConsignmentSellerOptionsUseCase sellerOptions;
        public final ListConsignmentWarehouseOptionsUseCase warehouseOptions;

        Consignments(ConsignmentStore store, ActorProvider actors, Clock clock, SellerLedgerStore ledger) {
            ConsignmentSupport support = new ConsignmentSupport(store, actors, clock, ledger);
            this.saveDocument = new SaveConsignmentDocumentService(support, actors, clock);
            this.adjust = new AdjustConsignmentStockService(support, actors, clock);
            this.available = new FindConsignmentAvailableService(support);
            this.sales = new RecordConsignmentSaleService(support, clock);
            this.saleReversals = new ReverseConsignmentSaleService(support, clock);
            this.returns = new ReceiveConsignmentReturnService(support, clock);
            this.unitDays = new CalculateConsignmentUnitDaysService(support, clock);
            this.stock = new SearchConsignmentStockService(support, clock);
            this.stats = new GetConsignmentStatsService(support);
            this.movements = new SearchConsignmentMovementsService(support);
            this.documents = new SearchConsignmentDocumentsService(support);
            this.document = new GetConsignmentDocumentService(support);
            this.sellerOptions = new ListConsignmentSellerOptionsService(support);
            this.warehouseOptions = new ListConsignmentWarehouseOptionsService(support);
        }
    }

    public static Consignments consignments(ConsignmentStore store, ActorProvider actors, Clock clock,
                                            SellerLedgerStore ledger) {
        return new Consignments(store, actors, clock, ledger);
    }

    /** Abonos al vendedor de lo cobrado por la tienda. */
    public static final class SellerProceeds {
        public final RecordProceedsSaleUseCase sales;
        public final ReverseProceedsSaleUseCase reversals;
        public final RefundSellerProceedsUseCase refunds;

        SellerProceeds(ConsignmentStore store, SellerLedgerStore ledger, Clock clock, String collection) {
            ProceedsSupport support = new ProceedsSupport(store, ledger, clock,
                    !"SELLER".equalsIgnoreCase(collection == null ? "" : collection.trim()), true);
            this.sales = new RecordProceedsSaleService(support);
            this.reversals = new ReverseProceedsSaleService(support);
            this.refunds = new RefundProceedsService(support);
        }
    }

    public static SellerProceeds sellerProceeds(ConsignmentStore store, SellerLedgerStore ledger, Clock clock,
                                                String collection) {
        return new SellerProceeds(store, ledger, clock, collection);
    }

    /** Disputas postventa. */
    public static final class Disputes {
        public final OpenDisputeUseCase open;
        public final RespondDisputeUseCase respond;
        public final ResolveDisputeUseCase resolve;
        public final CancelDisputeUseCase cancel;
        public final GetDisputeUseCase get;
        public final SearchDisputesUseCase search;
        public final GetDisputeStatsUseCase stats;
        public final FindOrderDisputeUseCase ofOrder;

        Disputes(DisputeStore store, SellerLedgerStore ledger, ActorProvider actors, Clock clock, int responseDays,
                 RefundSellerProceedsUseCase proceedsRefunds) {
            DisputeSupport support = new DisputeSupport(store, actors, clock, responseDays);
            this.open = new OpenDisputeService(support, actors);
            this.respond = new RespondDisputeService(support, actors, clock);
            this.resolve = new ResolveDisputeService(support, actors, ledger, clock, proceedsRefunds);
            this.cancel = new CancelDisputeService(support, actors, clock);
            this.get = new GetDisputeService(support);
            this.search = new SearchDisputesService(support);
            this.stats = new GetDisputeStatsService(support);
            this.ofOrder = new FindOrderDisputeService(support);
        }
    }

    public static Disputes disputes(DisputeStore store, SellerLedgerStore ledger, ActorProvider actors, Clock clock,
                                    int responseDays) {
        return new Disputes(store, ledger, actors, clock, responseDays, null);
    }

    public static Disputes disputes(DisputeStore store, SellerLedgerStore ledger, ActorProvider actors, Clock clock,
                                    int responseDays, RefundSellerProceedsUseCase proceedsRefunds) {
        return new Disputes(store, ledger, actors, clock, responseDays, proceedsRefunds);
    }

    /** Liquidaciones a vendedores. */
    public static final class Payouts {
        public final PreviewPayoutsUseCase preview;
        public final CreatePayoutBatchUseCase create;
        public final PayPayoutItemUseCase pay;
        public final PayAllPayoutItemsUseCase payAll;
        public final RejectPayoutItemUseCase reject;
        public final CancelPayoutBatchUseCase cancel;
        public final GetPayoutBatchUseCase get;
        public final SearchPayoutBatchesUseCase search;
        public final ExportPayoutFileUseCase exportFile;
        public final ExportPayoutCsvUseCase exportCsv;
        public final GetSellerBankAccountUseCase bankAccount;
        public final SaveSellerBankAccountUseCase saveBankAccount;
        public final ListPayoutFormatsUseCase formats;
        public final SavePayoutFormatUseCase saveFormat;
        public final PreviewPayoutFormatUseCase previewFormat;
        public final ListBanksUseCase banks;
        public final CreateBankUseCase createBank;
        public final UpdateBankUseCase updateBank;
        public final ListPayoutDispatchProblemsUseCase dispatchProblems;

        Payouts(PayoutStore store, SellerLedgerStore ledger, ActorProvider actors, Clock clock, int holdDays,
                PayoutDispatcher dispatcher) {
            PayoutSupport support = new PayoutSupport(store, ledger, actors, clock, Math.max(0, Math.min(holdDays, 90)),
                    dispatcher, true);
            this.preview = new PreviewPayoutsService(support);
            this.create = new CreatePayoutBatchService(support, actors, clock);
            this.pay = new PayPayoutItemService(support, actors);
            this.payAll = new PayAllPayoutItemsService(support, actors);
            this.reject = new RejectPayoutItemService(support, actors, clock);
            this.cancel = new CancelPayoutBatchService(support, actors, clock);
            this.get = new GetPayoutBatchService(support);
            this.search = new SearchPayoutBatchesService(support);
            ExportPayoutFileService exportFileService = new ExportPayoutFileService(support, actors, clock);
            this.exportFile = exportFileService;
            this.exportCsv = new ExportPayoutCsvService(exportFileService);
            this.bankAccount = new GetSellerBankAccountService(support);
            this.saveBankAccount = new SaveSellerBankAccountService(support, actors, clock);
            this.formats = new ListPayoutFormatsService(support);
            this.saveFormat = new SavePayoutFormatService(support, actors, clock);
            this.previewFormat = new PreviewPayoutFormatService(actors, clock);
            this.banks = new ListBanksService(support);
            this.createBank = new CreateBankService(support, actors, clock);
            this.updateBank = new UpdateBankService(support, actors, clock);
            this.dispatchProblems = new ListPayoutDispatchProblemsService(support);
        }
    }

    public static Payouts payouts(PayoutStore store, SellerLedgerStore ledger, ActorProvider actors, Clock clock,
                                  int holdDays) {
        return new Payouts(store, ledger, actors, clock, holdDays, null);
    }

    public static Payouts payouts(PayoutStore store, SellerLedgerStore ledger, ActorProvider actors, Clock clock,
                                  int holdDays, PayoutDispatcher dispatcher) {
        return new Payouts(store, ledger, actors, clock, holdDays, dispatcher);
    }

    /** Dispersión de liquidaciones por el proveedor de pagos. */
    public static final class PayoutDispatches {
        public final DispatchPayoutBatchUseCase dispatch;
        public final SyncPayoutBatchUseCase sync;
        public final SyncAllPayoutBatchesUseCase syncAll;
        public final HandlePayoutProviderEventUseCase providerEvents;
        public final ListProviderBanksUseCase providerBanks;
        public final MatchProviderBanksUseCase matchProviderBanks;

        PayoutDispatches(PayoutStore store, SellerLedgerStore ledger, Payouts payouts, PayoutDispatcher dispatcher,
                         ActorProvider actors, Clock clock, TransactionOperations tx) {
            PayoutDispatchSupport support = new PayoutDispatchSupport(store, ledger, dispatcher, clock, tx,
                    payouts.dispatchProblems);
            this.dispatch = new DispatchPayoutBatchService(support, store, actors, clock, payouts.get);
            this.sync = new SyncPayoutBatchService(support, store, actors, payouts.get);
            this.syncAll = new SyncAllPayoutBatchesService(support, store);
            this.providerEvents = new HandlePayoutProviderEventService(support, store);
            this.providerBanks = new ListProviderBanksService(support, store, actors);
            this.matchProviderBanks = new MatchProviderBanksService(support, store, actors);
        }
    }

    public static PayoutDispatches payoutDispatches(PayoutStore store, SellerLedgerStore ledger, Payouts payouts,
                                                    PayoutDispatcher dispatcher, ActorProvider actors, Clock clock,
                                                    TransactionOperations tx) {
        return new PayoutDispatches(store, ledger, payouts, dispatcher, actors, clock, tx);
    }

    /** Facturas de servicios del marketplace al vendedor. */
    public static final class SellerInvoices {
        public final PreviewSellerInvoicesUseCase preview;
        public final IssueSellerInvoicesUseCase issue;

        SellerInvoices(SellerInvoiceStore store, ServiceInvoicing invoicing, ActorProvider actors, Clock clock,
                       String taxRateId) {
            Long parsed = taxRateId == null || taxRateId.isBlank() ? null : Long.valueOf(taxRateId.trim());
            SellerInvoiceSupport support = new SellerInvoiceSupport(store, invoicing, clock, parsed, true);
            this.preview = new PreviewSellerInvoicesService(support, actors);
            this.issue = new IssueSellerInvoicesService(support, actors, clock);
        }
    }

    public static SellerInvoices sellerInvoices(SellerInvoiceStore store, ServiceInvoicing invoicing, ActorProvider actors,
                                                Clock clock, String taxRateId) {
        return new SellerInvoices(store, invoicing, actors, clock, taxRateId);
    }
}
