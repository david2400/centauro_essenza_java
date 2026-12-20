package com.essenza.draco.modules.marketplace.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.time.Clock;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.essenza.draco.modules.marketplace.application.input.consignment.AdjustConsignmentStockUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.GetConsignmentDocumentUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.GetConsignmentStatsUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.ListConsignmentSellerOptionsUseCase;
import com.essenza.draco.modules.marketplace.application.input.consignment.ListConsignmentWarehouseOptionsUseCase;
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
import com.essenza.draco.modules.marketplace.application.port.ConsignmentStore;
import com.essenza.draco.modules.marketplace.application.port.DisputeStore;
import com.essenza.draco.modules.marketplace.application.port.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.service.buyer_claim.CheckBuyerClaimableService;
import com.essenza.draco.modules.marketplace.application.service.buyer_claim.FindLatestBuyerClaimService;
import com.essenza.draco.modules.marketplace.application.service.buyer_claim.OpenBuyerClaimService;
import com.essenza.draco.modules.marketplace.application.service.consignment.AdjustConsignmentStockService;
import com.essenza.draco.modules.marketplace.application.service.consignment.CalculateConsignmentUnitDaysService;
import com.essenza.draco.modules.marketplace.application.service.consignment.ConsignmentSupport;
import com.essenza.draco.modules.marketplace.application.service.consignment.FindConsignmentAvailableService;
import com.essenza.draco.modules.marketplace.application.service.consignment.GetConsignmentDocumentService;
import com.essenza.draco.modules.marketplace.application.service.consignment.GetConsignmentStatsService;
import com.essenza.draco.modules.marketplace.application.service.consignment.ListConsignmentSellerOptionsService;
import com.essenza.draco.modules.marketplace.application.service.consignment.ListConsignmentWarehouseOptionsService;
import com.essenza.draco.modules.marketplace.application.service.consignment.ReceiveConsignmentReturnService;
import com.essenza.draco.modules.marketplace.application.service.consignment.RecordConsignmentSaleService;
import com.essenza.draco.modules.marketplace.application.service.consignment.ReverseConsignmentSaleService;
import com.essenza.draco.modules.marketplace.application.service.consignment.SaveConsignmentDocumentService;
import com.essenza.draco.modules.marketplace.application.service.consignment.SearchConsignmentDocumentsService;
import com.essenza.draco.modules.marketplace.application.service.consignment.SearchConsignmentMovementsService;
import com.essenza.draco.modules.marketplace.application.service.consignment.SearchConsignmentStockService;
import com.essenza.draco.modules.marketplace.application.service.dispute.CancelDisputeService;
import com.essenza.draco.modules.marketplace.application.service.dispute.DisputeSupport;
import com.essenza.draco.modules.marketplace.application.service.dispute.FindOrderDisputeService;
import com.essenza.draco.modules.marketplace.application.service.dispute.GetDisputeService;
import com.essenza.draco.modules.marketplace.application.service.dispute.GetDisputeStatsService;
import com.essenza.draco.modules.marketplace.application.service.dispute.OpenDisputeService;
import com.essenza.draco.modules.marketplace.application.service.dispute.ResolveDisputeService;
import com.essenza.draco.modules.marketplace.application.service.dispute.RespondDisputeService;
import com.essenza.draco.modules.marketplace.application.service.dispute.SearchDisputesService;
import com.essenza.draco.shared.common.marketplace.BuyerClaims;
import com.essenza.draco.shared.common.marketplace.ConsignmentReturns;
import com.essenza.draco.shared.security.ActorProvider;

/** Cableado de la fase 4: consignación, disputas y reclamos del comprador. */
class MarketplaceConsignmentDisputeWiringTest {

    private AnnotationConfigApplicationContext context;

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext();
        context.registerBean(ConsignmentStore.class, () -> mock(ConsignmentStore.class));
        context.registerBean(DisputeStore.class, () -> mock(DisputeStore.class));
        context.registerBean(SellerLedgerStore.class, () -> mock(SellerLedgerStore.class));
        context.registerBean(ActorProvider.class, () -> mock(ActorProvider.class));
        context.registerBean("marketplaceClock", Clock.class, Clock::systemUTC);
        context.register(ConsignmentSupport.class,
                SaveConsignmentDocumentService.class, AdjustConsignmentStockService.class, FindConsignmentAvailableService.class,
                RecordConsignmentSaleService.class, ReverseConsignmentSaleService.class, ReceiveConsignmentReturnService.class,
                CalculateConsignmentUnitDaysService.class, SearchConsignmentStockService.class, GetConsignmentStatsService.class,
                SearchConsignmentMovementsService.class, SearchConsignmentDocumentsService.class, GetConsignmentDocumentService.class,
                ListConsignmentSellerOptionsService.class, ListConsignmentWarehouseOptionsService.class,
                com.essenza.draco.modules.marketplace.application.service.consignment.ConsignmentReturnsAdapter.class,
                DisputeSupport.class,
                OpenDisputeService.class, RespondDisputeService.class, ResolveDisputeService.class, CancelDisputeService.class,
                GetDisputeService.class, SearchDisputesService.class, GetDisputeStatsService.class, FindOrderDisputeService.class,
                CheckBuyerClaimableService.class, FindLatestBuyerClaimService.class, OpenBuyerClaimService.class,
                com.essenza.draco.modules.marketplace.application.service.buyer_claim.BuyerClaimsAdapter.class);
        context.refresh();
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    @Test
    void consignmentPortsResolveToOneImplementationEach() {
        List<Class<?>> ports = List.of(SaveConsignmentDocumentUseCase.class, AdjustConsignmentStockUseCase.class,
                SearchConsignmentStockUseCase.class, GetConsignmentStatsUseCase.class, SearchConsignmentMovementsUseCase.class,
                SearchConsignmentDocumentsUseCase.class, GetConsignmentDocumentUseCase.class, ListConsignmentSellerOptionsUseCase.class,
                ListConsignmentWarehouseOptionsUseCase.class);
        for (Class<?> port : ports) {
            assertThat(context.getBeansOfType(port)).as(port.getSimpleName()).hasSize(1);
        }
    }

    @Test
    void disputePortsResolveToOneImplementationEach() {
        List<Class<?>> ports = List.of(OpenDisputeUseCase.class, RespondDisputeUseCase.class, ResolveDisputeUseCase.class,
                CancelDisputeUseCase.class, GetDisputeUseCase.class, SearchDisputesUseCase.class, GetDisputeStatsUseCase.class,
                FindOrderDisputeUseCase.class);
        for (Class<?> port : ports) {
            assertThat(context.getBeansOfType(port)).as(port.getSimpleName()).hasSize(1);
        }
    }

    @Test
    void sharedSpiContractsHaveASingleAdapterBean() {
        // Los consumidores de otros módulos inyectan los SPI compartidos: los adaptadores los implementan.
        assertThat(context.getBean(ConsignmentReturns.class))
                .isInstanceOf(com.essenza.draco.modules.marketplace.application.service.consignment.ConsignmentReturnsAdapter.class);
        assertThat(context.getBean(BuyerClaims.class))
                .isInstanceOf(com.essenza.draco.modules.marketplace.application.service.buyer_claim.BuyerClaimsAdapter.class);
    }
}
