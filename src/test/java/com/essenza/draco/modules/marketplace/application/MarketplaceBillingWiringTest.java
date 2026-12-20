package com.essenza.draco.modules.marketplace.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.time.Clock;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.essenza.draco.modules.marketplace.application.input.commission.AccrueCommissionUseCase;
import com.essenza.draco.modules.marketplace.application.input.commission.AccrueDueCommissionsUseCase;
import com.essenza.draco.modules.marketplace.application.input.commission.FindDueCommissionsUseCase;
import com.essenza.draco.modules.marketplace.application.input.commission.GetBillingSummaryUseCase;
import com.essenza.draco.modules.marketplace.application.input.commission.RecalculateCommissionUseCase;
import com.essenza.draco.modules.marketplace.application.input.commission.RecordSaleChangeUseCase;
import com.essenza.draco.modules.marketplace.application.input.commission.RefundCommissionUseCase;
import com.essenza.draco.modules.marketplace.application.input.commission.RecordCommissionRefundUseCase;
import com.essenza.draco.modules.marketplace.application.input.commission.SearchCommissionsUseCase;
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
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore;
import com.essenza.draco.modules.marketplace.application.output.payout.PayoutDispatcher;
import com.essenza.draco.modules.marketplace.application.output.repository.PayoutStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.services.commission.AccrueCommissionService;
import com.essenza.draco.modules.marketplace.application.services.commission.AccrueDueCommissionsService;
import com.essenza.draco.modules.marketplace.application.services.commission.CommissionSupport;
import com.essenza.draco.modules.marketplace.application.services.commission.FindDueCommissionsService;
import com.essenza.draco.modules.marketplace.application.services.commission.GetBillingSummaryService;
import com.essenza.draco.modules.marketplace.application.services.commission.RecalculateCommissionService;
import com.essenza.draco.modules.marketplace.application.services.commission.RecordCommissionRefundService;
import com.essenza.draco.modules.marketplace.application.services.commission.RecordSaleChangeService;
import com.essenza.draco.modules.marketplace.application.services.commission.SearchCommissionsService;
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
import com.essenza.draco.shared.common.marketplace.SellerCommissions;
import com.essenza.draco.shared.security.ActorProvider;

class MarketplaceBillingWiringTest {

    private AnnotationConfigApplicationContext context;

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext();
        context.registerBean(CommissionStore.class, () -> mock(CommissionStore.class));
        context.registerBean(SellerLedgerStore.class, () -> mock(SellerLedgerStore.class));
        context.registerBean(AssignmentStore.class, () -> mock(AssignmentStore.class));
        context.registerBean(PayoutStore.class, () -> mock(PayoutStore.class));
        context.registerBean(PayoutDispatcher.class, () -> mock(PayoutDispatcher.class));
        context.registerBean(ActorProvider.class, () -> mock(ActorProvider.class));
        context.registerBean(PlatformTransactionManager.class, () -> mock(PlatformTransactionManager.class));
        context.registerBean("marketplaceClock", Clock.class, Clock::systemUTC);
        context.register(CommissionSupport.class,
                RecordSaleChangeService.class, RecordCommissionRefundService.class, FindDueCommissionsService.class,
                AccrueCommissionService.class, AccrueDueCommissionsService.class, RecalculateCommissionService.class,
                SearchCommissionsService.class, GetBillingSummaryService.class,
                PayoutSupport.class,
                PreviewPayoutsService.class, CreatePayoutBatchService.class, PayPayoutItemService.class,
                PayAllPayoutItemsService.class, RejectPayoutItemService.class, CancelPayoutBatchService.class,
                GetPayoutBatchService.class, SearchPayoutBatchesService.class, ExportPayoutCsvService.class,
                ExportPayoutFileService.class, GetSellerBankAccountService.class, SaveSellerBankAccountService.class,
                ListPayoutFormatsService.class, SavePayoutFormatService.class, PreviewPayoutFormatService.class,
                ListBanksService.class, CreateBankService.class, UpdateBankService.class,
                ListPayoutDispatchProblemsService.class,
                PayoutDispatchSupport.class,
                DispatchPayoutBatchService.class, SyncPayoutBatchService.class, SyncAllPayoutBatchesService.class,
                HandlePayoutProviderEventService.class, ListProviderBanksService.class, MatchProviderBanksService.class,
                com.essenza.draco.modules.marketplace.application.services.commission.SellerCommissionsService.class);
        context.refresh();
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    @Test
    void everyCommissionInputPortHasExactlyOneImplementation() {
        List.of(SearchCommissionsUseCase.class, GetBillingSummaryUseCase.class, AccrueDueCommissionsUseCase.class,
                RecalculateCommissionUseCase.class, FindDueCommissionsUseCase.class, AccrueCommissionUseCase.class,
                RecordCommissionRefundUseCase.class, RecordSaleChangeUseCase.class, RefundCommissionUseCase.class)
                .forEach(port -> assertThat(context.getBeanNamesForType(port))
                        .as("implementaciones de " + port.getSimpleName()).hasSize(1));
    }

    @Test
    void everyPayoutInputPortHasExactlyOneImplementation() {
        List.of(PreviewPayoutsUseCase.class, CreatePayoutBatchUseCase.class, PayPayoutItemUseCase.class,
                PayAllPayoutItemsUseCase.class, RejectPayoutItemUseCase.class, CancelPayoutBatchUseCase.class,
                GetPayoutBatchUseCase.class, SearchPayoutBatchesUseCase.class, ExportPayoutCsvUseCase.class,
                ExportPayoutFileUseCase.class, GetSellerBankAccountUseCase.class, SaveSellerBankAccountUseCase.class,
                ListPayoutFormatsUseCase.class, SavePayoutFormatUseCase.class, PreviewPayoutFormatUseCase.class,
                ListBanksUseCase.class, CreateBankUseCase.class, UpdateBankUseCase.class,
                ListPayoutDispatchProblemsUseCase.class, DispatchPayoutBatchUseCase.class, SyncPayoutBatchUseCase.class,
                SyncAllPayoutBatchesUseCase.class, HandlePayoutProviderEventUseCase.class, ListProviderBanksUseCase.class,
                MatchProviderBanksUseCase.class)
                .forEach(port -> assertThat(context.getBeanNamesForType(port))
                        .as("implementaciones de " + port.getSimpleName()).hasSize(1));
    }

    @Test
    void commissionsSpiResolvesToTheAdapterWithoutAmbiguity() {
        assertThat(context.getBeanNamesForType(SellerCommissions.class)).hasSize(1);
        assertThat(context.getBean(SellerCommissions.class))
                .isInstanceOf(com.essenza.draco.modules.marketplace.application.services.commission.SellerCommissionsService.class);
    }
}
