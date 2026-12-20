package com.essenza.draco.modules.marketplace.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.time.Clock;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.essenza.draco.modules.marketplace.application.input.assignment.AssignPlanUseCase;
import com.essenza.draco.modules.marketplace.application.input.assignment.CancelPlanAssignmentUseCase;
import com.essenza.draco.modules.marketplace.application.input.assignment.ListSellerAssignmentsUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer.CreateOfferUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer.GetOfferStatsUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer.GetOfferUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer.ListOfferEventsUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer.SearchOffersUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer.TransitionOfferUseCase;
import com.essenza.draco.modules.marketplace.application.input.offer.UpdateOfferUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferSaleStore;
import com.essenza.draco.modules.marketplace.application.output.repository.OfferStore;
import com.essenza.draco.modules.marketplace.application.output.repository.PlanStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.modules.marketplace.application.services.assignment.AssignPlanService;
import com.essenza.draco.modules.marketplace.application.services.assignment.AssignmentSupport;
import com.essenza.draco.modules.marketplace.application.services.assignment.CancelPlanAssignmentService;
import com.essenza.draco.modules.marketplace.application.services.assignment.ListSellerAssignmentsService;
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
import com.essenza.draco.modules.marketplace.application.services.offer_stock.OfferStockSupport;
import com.essenza.draco.modules.marketplace.application.services.offer_stock.ReleaseOfferOrderService;
import com.essenza.draco.modules.marketplace.application.services.offer_stock.ReserveOfferLineService;
import com.essenza.draco.modules.marketplace.application.services.offer_stock.RestockOfferOrderService;
import com.essenza.draco.shared.common.catalog.SkuPricing;
import com.essenza.draco.shared.common.marketplace.OfferStock;
import com.essenza.draco.shared.security.ActorProvider;

class MarketplaceOfferWiringTest {

    private AnnotationConfigApplicationContext context;

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext();
        context.registerBean(OfferStore.class, () -> mock(OfferStore.class));
        context.registerBean(SellerStore.class, () -> mock(SellerStore.class));
        context.registerBean(AssignmentStore.class, () -> mock(AssignmentStore.class));
        context.registerBean(PlanStore.class, () -> mock(PlanStore.class));
        context.registerBean(OfferSaleStore.class, () -> mock(OfferSaleStore.class));
        context.registerBean(SkuPricing.class, () -> mock(SkuPricing.class));
        context.registerBean(ActorProvider.class, () -> mock(ActorProvider.class));
        context.registerBean("marketplaceClock", Clock.class, Clock::systemUTC);
        context.register(AssignmentSupport.class, OfferSupport.class, OfferStockSupport.class,
                ListSellerAssignmentsService.class, AssignPlanService.class, CancelPlanAssignmentService.class,
                SearchOffersService.class, GetOfferStatsService.class, GetOfferService.class,
                ListOfferEventsService.class, CreateOfferService.class, UpdateOfferService.class,
                TransitionOfferService.class,
                LockOfferForSaleService.class, FindSaleOffersService.class, FindOwnSellerService.class,
                ReserveOfferLineService.class, CommitOfferOrderService.class, ReleaseOfferOrderService.class,
                RestockOfferOrderService.class, FindOfferReservationsService.class,
                com.essenza.draco.modules.marketplace.application.services.offer_stock.OfferStockService.class);
        context.refresh();
    }

    @AfterEach
    void close() {
        context.close();
    }

    @Test
    void cadaPuertoTieneUnaSolaImplementacion() {
        for (Class<?> port : List.of(
                ListSellerAssignmentsUseCase.class, AssignPlanUseCase.class, CancelPlanAssignmentUseCase.class,
                SearchOffersUseCase.class, GetOfferStatsUseCase.class, GetOfferUseCase.class,
                ListOfferEventsUseCase.class, CreateOfferUseCase.class, UpdateOfferUseCase.class,
                TransitionOfferUseCase.class)) {
            assertThat(context.getBeansOfType(port)).as(port.getSimpleName()).hasSize(1);
        }
    }

    @Test
    void elSpiDeStockTieneUnaSolaImplementacionSinAmbiguedad() {
        assertThat(context.getBeansOfType(OfferStock.class)).hasSize(1);
        assertThat(context.getBean(OfferStock.class)).isInstanceOf(com.essenza.draco.modules.marketplace.application.services.offer_stock.OfferStockService.class);
    }
}
