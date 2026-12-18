package com.essenza.draco.modules.inventory.application;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.*;
import com.essenza.draco.modules.inventory.application.input.purchase.*;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore.OrderRow;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseStockEntry;
import com.essenza.draco.modules.inventory.application.services.purchase.*;
import com.essenza.draco.modules.inventory.infrastructure.inbound.rest.PurchaseOrderController;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.security.RequestActor;
import org.junit.jupiter.api.*;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionSynchronizationManager;

class PurchaseOrderWiringTest {
    static final List<Class<?>> SERVICES = List.of(CreatePurchaseOrderService.class, UpdatePurchaseOrderService.class,
            SendPurchaseOrderService.class, CancelPurchaseOrderService.class, ClosePurchaseOrderService.class,
            ReceivePurchaseOrderService.class, FindPurchaseOrderByIdService.class, SearchPurchaseOrdersService.class,
            GetPurchaseOrderStatsService.class, FindPurchaseSuppliersService.class, FindPurchaseSupplierProductsService.class,
            SuggestPurchaseOrdersService.class, FindPurchaseWarehousesService.class);
    private AnnotationConfigApplicationContext context;
    private PurchaseOrderStore store;
    private PurchaseStockEntry stock;
    private final Transactions transactions = new Transactions();

    @Configuration
    @EnableTransactionManagement(proxyTargetClass = true)
    static class Config {
    }

    @BeforeEach
    void setUp() {
        store = mock(PurchaseOrderStore.class);
        stock = mock(PurchaseStockEntry.class);
        var actor = new RequestActor(42L, "u", "Compras", Set.of("COMPRAS.VER", "COMPRAS.GESTIONAR", "COMPRAS.RECIBIR"));
        var support = new PurchaseOrderSupport(store, () -> actor, Clock.fixed(PurchaseOrderServicesTest.NOW, ZoneOffset.UTC));
        context = new AnnotationConfigApplicationContext();
        context.registerBean(Transactions.class, () -> transactions);
        context.registerBean(PurchaseOrderStore.class, () -> store);
        context.registerBean(PurchaseStockEntry.class, () -> stock);
        context.registerBean(PurchaseOrderSupport.class, () -> support);
        context.register(Config.class, PurchaseOrderService.class, PurchaseOrderController.class);
        context.register(SERVICES.toArray(Class<?>[]::new));
        context.refresh();
    }

    @AfterEach
    void close() {
        context.close();
    }

    @Test
    void trecePuertosUnicosYControladorSinServiciosConcretos() {
        var facade = context.getBean(PurchaseOrderService.class);
        for (Class<?> service : SERVICES) {
            Class<?>[] ports = service.getInterfaces();
            assertThat(ports).hasSize(1);
            assertThat(context.getBeansOfType(ports[0])).hasSize(1);
            assertThat(ports[0].isInstance(facade)).isFalse();
        }
        long injectedPorts = Arrays.stream(PurchaseOrderController.class.getDeclaredFields())
                .filter(f -> !java.lang.reflect.Modifier.isStatic(f.getModifiers()))
                .peek(f -> assertThat(f.getType().getPackageName()).endsWith(".application.input.purchase"))
                .peek(f -> assertThat(f.getType().isInterface()).isTrue()).count();
        assertThat(injectedPorts).isEqualTo(13);
    }

    @Test
    void cadaServicioTieneUnaSolaOperacionYElAtributoTransaccionalCorrecto() {
        Set<Class<?>> writes = Set.of(CreatePurchaseOrderService.class, UpdatePurchaseOrderService.class,
                SendPurchaseOrderService.class, CancelPurchaseOrderService.class, ClosePurchaseOrderService.class,
                ReceivePurchaseOrderService.class);
        var source = new AnnotationTransactionAttributeSource();
        for (Class<?> service : SERVICES) {
            var methods = Arrays.stream(service.getDeclaredMethods())
                    .filter(m -> java.lang.reflect.Modifier.isPublic(m.getModifiers()) && !m.isSynthetic()).toList();
            assertThat(methods).hasSize(1);
            var method = methods.getFirst();
            var attr = source.getTransactionAttribute(method, service);
            assertThat(attr).as(service.getSimpleName()).isNotNull();
            assertThat(attr.isReadOnly()).isEqualTo(!writes.contains(service));
        }
    }

    @Test
    void recibirDesdeElControladorMantieneStockDentroDeLaTransaccion() {
        prepareReceipt();
        doAnswer(inv -> {
            assertThat(TransactionSynchronizationManager.isActualTransactionActive()).isTrue();
            return null;
        }).when(stock).receive(anyLong(), anyString(), anyLong(), anyList());
        when(store.setStatus(anyLong(), anyInt(), anyString(), any(), anyBoolean(), anyBoolean(), any())).thenReturn(true);

        context.getBean(PurchaseOrderController.class).receive(1L, request());

        assertThat(transactions.commits).isEqualTo(1);
        assertThat(transactions.rollbacks).isZero();
        assertThat(transactions.readOnly).isFalse();
    }

    @Test
    void falloDeStockSolicitaRollbackSinCambiarEstadoNiRegistrarEvento() {
        prepareReceipt();
        doThrow(new IllegalStateException("stock unavailable")).when(stock).receive(anyLong(), anyString(), anyLong(), anyList());
        assertThatThrownBy(() -> context.getBean(ReceivePurchaseOrderUseCase.class).receive(1L, request()))
                .isInstanceOf(IllegalStateException.class);
        assertThat(transactions.rollbacks).isEqualTo(1);
        assertThat(transactions.commits).isZero();
        verify(store, never()).setStatus(anyLong(), anyInt(), anyString(), any(), anyBoolean(), anyBoolean(), any());
        verify(store, never()).addEvent(anyLong(), anyString(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void conflictoTrasEntradaDeStockTambienSolicitaRollback() {
        prepareReceipt();
        assertThatThrownBy(() -> context.getBean(ReceivePurchaseOrderUseCase.class).receive(1L, request()))
                .isInstanceOf(ConflictException.class);
        verify(stock).receive(anyLong(), anyString(), anyLong(), anyList());
        assertThat(transactions.rollbacks).isEqualTo(1);
        assertThat(transactions.commits).isZero();
    }

    @Test
    void consultaEstadisticasEsDeSoloLectura() {
        context.getBean(GetPurchaseOrderStatsUseCase.class).stats();
        assertThat(transactions.readOnly).isTrue();
        assertThat(transactions.commits).isEqualTo(1);
    }

    private void prepareReceipt() {
        var summary = new OrderSummaryDto(1L, "OC-1", 2L, "Proveedor", 3L, "Bodega", "SENT", null,
                false, BigDecimal.TEN, 2, 0, PurchaseOrderServicesTest.NOW);
        var row = new OrderRow(summary, "COP", null, null, null, null, 4, "Compras");
        when(store.find(eq(42L), eq(1L), anyBoolean())).thenReturn(Optional.of(row));
        when(store.lines(1L)).thenReturn(List.of(new LineDto(9L, 11L, 22L, "SKU", "Producto", "P", 2, 0, 2,
                BigDecimal.TEN, new BigDecimal("20"))));
        when(store.insertReceipt(anyLong(), anyLong(), anyLong(), any(), any(), anyInt(), any(), any(), any())).thenReturn(77L);
    }

    private ReceiveRequest request() {
        return new ReceiveRequest(null, null, List.of(new ReceiveLine(9L, 1)), 4);
    }

    static class Transactions extends AbstractPlatformTransactionManager {
        int commits;
        int rollbacks;
        boolean readOnly;

        @Override
        protected Object doGetTransaction() { return new Object(); }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) { readOnly = definition.isReadOnly(); }

        @Override
        protected void doCommit(DefaultTransactionStatus status) { commits++; }

        @Override
        protected void doRollback(DefaultTransactionStatus status) { rollbacks++; }
    }
}
