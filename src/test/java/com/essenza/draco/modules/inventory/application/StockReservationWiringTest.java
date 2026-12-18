package com.essenza.draco.modules.inventory.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.essenza.draco.modules.inventory.application.output.repository.InventoryMovementRepository;
import com.essenza.draco.modules.inventory.application.output.repository.LegacyStockProjectionPort;
import com.essenza.draco.modules.inventory.application.output.repository.MainWarehousePort;
import com.essenza.draco.modules.inventory.application.output.repository.StockItemRepository;
import com.essenza.draco.modules.inventory.application.output.repository.StockReservationRepository;
import com.essenza.draco.modules.inventory.application.services.reservation.CommitOrderReservationsService;
import com.essenza.draco.modules.inventory.application.services.reservation.FindOrderReservationsService;
import com.essenza.draco.modules.inventory.application.services.reservation.ReleaseOrderReservationsService;
import com.essenza.draco.modules.inventory.application.services.reservation.ReserveLineService;
import com.essenza.draco.modules.inventory.application.services.reservation.RestockOrderReservationsService;
import com.essenza.draco.modules.inventory.application.services.reservation.StockReservationServiceImpl;
import com.essenza.draco.modules.inventory.application.services.reservation.StockReservationSupport;
import com.essenza.draco.shared.common.inventory.StockReservations;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;

class StockReservationWiringTest {

    private AnnotationConfigApplicationContext context;
    private final Transactions transactions = new Transactions();

    @Configuration
    @EnableTransactionManagement(proxyTargetClass = true)
    static class Config {
    }

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext();
        context.registerBean(Transactions.class, () -> transactions);
        context.registerBean(StockReservationRepository.class, () -> mock(StockReservationRepository.class));
        context.registerBean(StockItemRepository.class, () -> mock(StockItemRepository.class));
        context.registerBean(MainWarehousePort.class, () -> mock(MainWarehousePort.class));
        context.registerBean(InventoryMovementRepository.class, () -> mock(InventoryMovementRepository.class));
        context.registerBean(LegacyStockProjectionPort.class, () -> mock(LegacyStockProjectionPort.class));
        context.register(Config.class, StockReservationSupport.class, ReserveLineService.class,
                CommitOrderReservationsService.class, ReleaseOrderReservationsService.class,
                RestockOrderReservationsService.class, FindOrderReservationsService.class,
                StockReservationServiceImpl.class);
        context.refresh();
    }

    @AfterEach
    void close() {
        context.close();
    }

    @Test
    void elContratoCompartidoTieneUnaSolaImplementacion() {
        assertThat(context.getBeansOfType(StockReservations.class)).hasSize(1);
        assertThat(context.getBean(StockReservations.class)).isInstanceOf(StockReservationServiceImpl.class);
    }

    @Test
    void compromisoDesdeLaFachadaSeEjecutaEnUnaTransaccion() {
        when(context.getBean(StockReservationRepository.class).byOrder(anyLong())).thenReturn(List.of());

        context.getBean(StockReservations.class).commitOrder(7L);

        assertThat(transactions.commits).isEqualTo(1);
        assertThat(transactions.rollbacks).isZero();
        assertThat(transactions.readOnly).isFalse();
    }

    @Test
    void consultaDeReservasEsDeSoloLectura() {
        when(context.getBean(StockReservationRepository.class).byOrder(anyLong())).thenReturn(List.of());

        context.getBean(StockReservations.class).reservations(7L);

        assertThat(transactions.readOnly).isTrue();
        assertThat(transactions.commits).isEqualTo(1);
    }

    @Test
    void todasLasOperacionesConservanSuAtributoTransaccional() {
        var source = new org.springframework.transaction.annotation.AnnotationTransactionAttributeSource();
        for (Class<?> type : List.of(ReserveLineService.class, CommitOrderReservationsService.class,
                ReleaseOrderReservationsService.class, RestockOrderReservationsService.class,
                FindOrderReservationsService.class)) {
            for (var method : type.getDeclaredMethods()) {
                if (!java.lang.reflect.Modifier.isPublic(method.getModifiers())) {
                    continue;
                }
                var attribute = source.getTransactionAttribute(method, type);
                assertThat(attribute).as(type.getSimpleName() + "." + method.getName()).isNotNull();
                assertThat(attribute.isReadOnly()).isEqualTo(type == FindOrderReservationsService.class);
            }
        }
    }

    static class Transactions extends AbstractPlatformTransactionManager {
        int commits;
        int rollbacks;
        boolean readOnly;

        @Override
        protected Object doGetTransaction() {
            return new Object();
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {
            readOnly = definition.isReadOnly();
        }

        @Override
        protected void doCommit(DefaultTransactionStatus status) {
            commits++;
        }

        @Override
        protected void doRollback(DefaultTransactionStatus status) {
            rollbacks++;
        }
    }
}
