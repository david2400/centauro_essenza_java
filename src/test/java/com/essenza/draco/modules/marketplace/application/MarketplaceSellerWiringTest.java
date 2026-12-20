package com.essenza.draco.modules.marketplace.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.time.Clock;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.marketplace.application.input.seller.CreateSellerUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller.GetSellerStatsUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller.GetSellerUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller.ListSellerEventsUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller.LookupSellersUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller.SearchSellersUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller.TransitionSellerUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller.UpdateSellerUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_account.AdjustSellerAccountUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_account.GenerateSellerFeesUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_account.GetSellerStatementUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_account.RegisterSellerPaymentUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_account.RegisterSellerSettlementUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_document.DownloadSellerDocumentUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_document.ListSellerDocumentsUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_document.ReviewSellerDocumentUseCase;
import com.essenza.draco.modules.marketplace.application.input.seller_document.UploadSellerDocumentUseCase;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.CommissionStore;
import com.essenza.draco.modules.marketplace.application.output.storage.DocumentStorage;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.modules.marketplace.application.services.seller.CreateSellerService;
import com.essenza.draco.modules.marketplace.application.services.seller.GetSellerService;
import com.essenza.draco.modules.marketplace.application.services.seller.GetSellerStatsService;
import com.essenza.draco.modules.marketplace.application.services.seller.ListSellerEventsService;
import com.essenza.draco.modules.marketplace.application.services.seller.LookupSellersService;
import com.essenza.draco.modules.marketplace.application.services.seller.SearchSellersService;
import com.essenza.draco.modules.marketplace.application.services.seller.SellerSupport;
import com.essenza.draco.modules.marketplace.application.services.seller.TransitionSellerService;
import com.essenza.draco.modules.marketplace.application.services.seller.UpdateSellerService;
import com.essenza.draco.modules.marketplace.application.services.seller_account.AdjustSellerAccountService;
import com.essenza.draco.modules.marketplace.application.services.seller_account.GenerateSellerFeesService;
import com.essenza.draco.modules.marketplace.application.services.seller_account.GetSellerStatementService;
import com.essenza.draco.modules.marketplace.application.services.seller_account.RegisterSellerPaymentService;
import com.essenza.draco.modules.marketplace.application.services.seller_account.RegisterSellerSettlementService;
import com.essenza.draco.modules.marketplace.application.services.seller_account.SellerAccountSupport;
import com.essenza.draco.modules.marketplace.application.services.seller_document.DownloadSellerDocumentService;
import com.essenza.draco.modules.marketplace.application.services.seller_document.ListSellerDocumentsService;
import com.essenza.draco.modules.marketplace.application.services.seller_document.ReviewSellerDocumentService;
import com.essenza.draco.modules.marketplace.application.services.seller_document.SellerDocumentSupport;
import com.essenza.draco.modules.marketplace.application.services.seller_document.UploadSellerDocumentService;
import com.essenza.draco.shared.security.ActorProvider;

class MarketplaceSellerWiringTest {

    private AnnotationConfigApplicationContext context;

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext();
        context.registerBean(SellerStore.class, () -> mock(SellerStore.class));
        context.registerBean(AssignmentStore.class, () -> mock(AssignmentStore.class));
        context.registerBean(SellerLedgerStore.class, () -> mock(SellerLedgerStore.class));
        context.registerBean(CommissionStore.class, () -> mock(CommissionStore.class));
        context.registerBean(DocumentStorage.class, () -> mock(DocumentStorage.class));
        context.registerBean(ActorProvider.class, () -> mock(ActorProvider.class));
        context.registerBean("marketplaceClock", Clock.class, Clock::systemUTC);
        context.register(SellerSupport.class, SellerAccountSupport.class, SellerDocumentSupport.class,
                SearchSellersService.class, LookupSellersService.class, GetSellerStatsService.class,
                GetSellerService.class, ListSellerEventsService.class, CreateSellerService.class,
                UpdateSellerService.class, TransitionSellerService.class,
                GetSellerStatementService.class, RegisterSellerPaymentService.class,
                RegisterSellerSettlementService.class, AdjustSellerAccountService.class,
                GenerateSellerFeesService.class,
                ListSellerDocumentsService.class, UploadSellerDocumentService.class,
                ReviewSellerDocumentService.class, DownloadSellerDocumentService.class);
        context.refresh();
    }

    @AfterEach
    void close() {
        context.close();
    }

    @Test
    void cadaPuertoTieneUnaSolaImplementacion() {
        for (Class<?> port : List.of(
                SearchSellersUseCase.class, LookupSellersUseCase.class, GetSellerStatsUseCase.class,
                GetSellerUseCase.class, ListSellerEventsUseCase.class, CreateSellerUseCase.class,
                UpdateSellerUseCase.class, TransitionSellerUseCase.class,
                GetSellerStatementUseCase.class, RegisterSellerPaymentUseCase.class,
                RegisterSellerSettlementUseCase.class, AdjustSellerAccountUseCase.class,
                GenerateSellerFeesUseCase.class,
                ListSellerDocumentsUseCase.class, UploadSellerDocumentUseCase.class,
                ReviewSellerDocumentUseCase.class, DownloadSellerDocumentUseCase.class)) {
            assertThat(context.getBeansOfType(port)).as(port.getSimpleName()).hasSize(1);
        }
    }

    @Test
    void lasTransaccionesSiguenElPatronDelModulo() throws Exception {
        for (Class<?> type : List.of(SearchSellersService.class, LookupSellersService.class,
                GetSellerStatsService.class, GetSellerService.class, ListSellerEventsService.class,
                GetSellerStatementService.class, ListSellerDocumentsService.class)) {
            for (var method : type.getDeclaredMethods()) {
                if (!java.lang.reflect.Modifier.isPublic(method.getModifiers())) {
                    continue;
                }
                Transactional tx = method.getAnnotation(Transactional.class);
                assertThat(tx).as(type.getSimpleName() + "." + method.getName()).isNotNull();
                assertThat(tx.readOnly()).as(type.getSimpleName() + "." + method.getName()).isTrue();
            }
        }
        for (Class<?> type : List.of(CreateSellerService.class, UpdateSellerService.class,
                TransitionSellerService.class, RegisterSellerPaymentService.class,
                RegisterSellerSettlementService.class, AdjustSellerAccountService.class,
                GenerateSellerFeesService.class, UploadSellerDocumentService.class,
                ReviewSellerDocumentService.class, DownloadSellerDocumentService.class)) {
            for (var method : type.getDeclaredMethods()) {
                if (!java.lang.reflect.Modifier.isPublic(method.getModifiers())) {
                    continue;
                }
                assertThat(method.getAnnotation(Transactional.class))
                        .as(type.getSimpleName() + "." + method.getName()).isNotNull();
            }
        }
    }
}
