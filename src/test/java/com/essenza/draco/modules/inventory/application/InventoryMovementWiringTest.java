package com.essenza.draco.modules.inventory.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.essenza.draco.modules.inventory.application.dto.InventoryMovementDto;
import com.essenza.draco.modules.inventory.application.dto.SkuRef;
import com.essenza.draco.modules.inventory.application.input.movement.FindInventoryMovementsUseCase;
import com.essenza.draco.modules.inventory.application.input.movement.ReceiveInitialStockUseCase;
import com.essenza.draco.modules.inventory.application.input.movement.RegisterEntryUseCase;
import com.essenza.draco.modules.inventory.application.input.movement.RegisterExitUseCase;
import com.essenza.draco.modules.inventory.application.input.movement.RegisterTransferUseCase;
import com.essenza.draco.modules.inventory.application.input.stock.AlignStockUseCase;
import com.essenza.draco.modules.inventory.application.input.stock.FindStockUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.InventoryMovementRepository;
import com.essenza.draco.modules.inventory.application.output.repository.LegacyStockProjectionPort;
import com.essenza.draco.modules.inventory.application.output.repository.MainWarehousePort;
import com.essenza.draco.modules.inventory.application.output.repository.SkuCatalogPort;
import com.essenza.draco.modules.inventory.application.output.repository.StockItemRepository;
import com.essenza.draco.modules.inventory.application.services.movement.InventoryMovementServiceImpl;
import com.essenza.draco.modules.inventory.application.services.movement.AlignStockService;
import com.essenza.draco.modules.inventory.application.services.movement.FindInventoryMovementsService;
import com.essenza.draco.modules.inventory.application.services.movement.InventoryMovementSupport;
import com.essenza.draco.modules.inventory.application.services.movement.ReceiveInitialStockService;
import com.essenza.draco.modules.inventory.application.services.movement.RegisterEntryService;
import com.essenza.draco.modules.inventory.application.services.movement.RegisterExitService;
import com.essenza.draco.modules.inventory.application.services.movement.RegisterTransferService;
import com.essenza.draco.modules.inventory.application.services.stock.FindStockService;
import com.essenza.draco.modules.inventory.domain.model.StockItem;
import com.essenza.draco.modules.inventory.infrastructure.inbound.rest.InventoryMovementController;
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

class InventoryMovementWiringTest {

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
        context.registerBean(InventoryMovementRepository.class, () -> mock(InventoryMovementRepository.class));
        context.registerBean(StockItemRepository.class, () -> mock(StockItemRepository.class));
        context.registerBean(SkuCatalogPort.class, () -> mock(SkuCatalogPort.class));
        context.registerBean(MainWarehousePort.class, () -> mock(MainWarehousePort.class));
        context.registerBean(LegacyStockProjectionPort.class, () -> mock(LegacyStockProjectionPort.class));
        context.register(Config.class, InventoryMovementSupport.class, RegisterEntryService.class,
                RegisterExitService.class, RegisterTransferService.class, AlignStockService.class,
                ReceiveInitialStockService.class, FindStockService.class, FindInventoryMovementsService.class,
                InventoryMovementServiceImpl.class, InventoryMovementController.class);
        context.refresh();
    }

    @AfterEach
    void close() {
        context.close();
    }

    @Test
    void cadaPuertoTieneUnSoloServicioYLaFachadaNoCompite() {
        for (Class<?> port : List.of(RegisterEntryUseCase.class, RegisterExitUseCase.class, RegisterTransferUseCase.class,
                AlignStockUseCase.class, ReceiveInitialStockUseCase.class, FindStockUseCase.class,
                FindInventoryMovementsUseCase.class)) {
            assertThat(context.getBeansOfType(port)).hasSize(1);
            assertThat(port.isInstance(context.getBean(InventoryMovementServiceImpl.class))).isFalse();
        }
        for (var field : InventoryMovementController.class.getDeclaredFields()) {
            assertThat(field.getType().isInterface()).isTrue();
            assertThat(field.getType().getPackageName()).contains(".application.input.movement");
        }
        assertThat(context.getBean(InventoryMovementController.class)).isNotNull();
    }

    @Test
    void entradaDesdeElControladorSeEjecutaEnUnaTransaccion() {
        prepareEntry();

        InventoryMovementDto result = context.getBean(InventoryMovementController.class).entry(entry());

        assertThat(result.getType()).isEqualTo("ENTRY");
        assertThat(transactions.commits).isEqualTo(1);
        assertThat(transactions.rollbacks).isZero();
        assertThat(transactions.readOnly).isFalse();
    }

    @Test
    void falloDeLaProyeccionMarcaRollbackDeTodaLaOperacion() {
        prepareEntry();
        doThrow(new IllegalStateException("projection failed"))
                .when(context.getBean(LegacyStockProjectionPort.class)).refresh(3L);

        assertThatThrownBy(() -> context.getBean(InventoryMovementController.class).entry(entry()))
                .isInstanceOf(IllegalStateException.class).hasMessage("projection failed");

        assertThat(transactions.commits).isZero();
        assertThat(transactions.rollbacks).isEqualTo(1);
    }

    @Test
    void consultasConservanTransaccionesDeSoloLectura() {
        context.getBean(FindStockUseCase.class).find(null, null, null);
        assertThat(transactions.readOnly).isTrue();
        context.getBean(FindInventoryMovementsUseCase.class).list(org.springframework.data.domain.Pageable.unpaged());
        assertThat(transactions.readOnly).isTrue();
        assertThat(transactions.commits).isEqualTo(2);
    }

    @Test
    void todasLasOperacionesConservanSuAtributoTransaccional() {
        var source = new org.springframework.transaction.annotation.AnnotationTransactionAttributeSource();
        for (Class<?> type : List.of(RegisterEntryService.class, RegisterExitService.class, RegisterTransferService.class,
                AlignStockService.class, ReceiveInitialStockService.class, FindStockService.class,
                FindInventoryMovementsService.class)) {
            for (var method : type.getDeclaredMethods()) {
                var attribute = source.getTransactionAttribute(method, type);
                assertThat(attribute).as(type.getSimpleName() + "." + method.getName()).isNotNull();
                assertThat(attribute.isReadOnly()).isEqualTo(type == FindStockService.class || type == FindInventoryMovementsService.class);
            }
        }
    }

    private void prepareEntry() {
        when(context.getBean(SkuCatalogPort.class).resolve(3L, null)).thenReturn(new SkuRef(7L, 3L));
        when(context.getBean(StockItemRepository.class).lockOrEmpty(7L, 3L, 1L)).thenReturn(StockItem.empty(7L, 3L, 1L));
        when(context.getBean(InventoryMovementRepository.class).save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    private InventoryMovementDto entry() {
        var dto = new InventoryMovementDto();
        dto.setProductId(3L);
        dto.setToWarehouseId(1L);
        dto.setQuantity(4);
        return dto;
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
