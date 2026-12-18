package com.essenza.draco.modules.inventory.application;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.*;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore.*;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseStockEntry;
import com.essenza.draco.modules.inventory.application.services.purchase.*;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules.Status;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.ForbiddenException;
import com.essenza.draco.shared.security.RequestActor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class PurchaseOrderServicesTest {
    static final Instant NOW = Instant.parse("2026-11-09T15:00:00Z");
    static final LocalDate TODAY = LocalDate.of(2026, 11, 9);
    static final BigDecimal COST = new BigDecimal("10.00");
    @Mock PurchaseOrderStore store;
    @Mock PurchaseStockEntry stock;
    private RequestActor actor;
    private Status current;
    private PurchaseOrderService orders;

    @BeforeEach
    void setUp() {
        actor = new RequestActor(42L, "buyer", "Compras", Set.of("COMPRAS.VER", "COMPRAS.GESTIONAR", "COMPRAS.RECIBIR"));
        current = Status.SENT;
        var support = new PurchaseOrderSupport(store, () -> actor, Clock.fixed(NOW, ZoneId.of("America/Bogota")));
        orders = new PurchaseOrderService(new CreatePurchaseOrderService(store, support), new UpdatePurchaseOrderService(store, support),
                new SendPurchaseOrderService(store, support), new CancelPurchaseOrderService(store, support),
                new ClosePurchaseOrderService(support), new ReceivePurchaseOrderService(store, stock, support),
                new FindPurchaseOrderByIdService(support), new SearchPurchaseOrdersService(store, support),
                new GetPurchaseOrderStatsService(store, support), new FindPurchaseSuppliersService(store, support),
                new FindPurchaseSupplierProductsService(store, support), new SuggestPurchaseOrdersService(store, support),
                new FindPurchaseWarehousesService(store, support));
        lenient().when(store.find(eq(42L), eq(1L), anyBoolean())).thenAnswer(inv -> Optional.of(row()));
        lenient().when(store.lines(1L)).thenReturn(List.of(line()));
        lenient().when(store.supplier(2L)).thenReturn(Optional.of(new SupplierRef(2L, "Proveedor", "ACTIVE", "COP", 5, null)));
        lenient().when(store.activeWarehouse(3L)).thenReturn(Optional.of("Bodega"));
        lenient().when(store.supplierProducts(2L)).thenReturn(Map.of(11L,
                new SupplierProductDto(11L, 22L, "SKU", "Producto", "PROV-SKU", COST, 1, true)));
        lenient().when(store.skus(anyCollection())).thenReturn(Map.of(11L, new SkuInfo(11L, 22L, "SKU", "Producto")));
        lenient().when(store.setStatus(eq(1L), eq(4), anyString(), any(), anyBoolean(), anyBoolean(), eq(NOW)))
                .thenAnswer(inv -> { current = Status.valueOf(inv.getArgument(2)); return true; });
    }

    @ParameterizedTest
    @ValueSource(strings = {"create", "update", "send", "cancel", "close", "receive", "get", "search", "stats", "suppliers", "products", "suggestions", "warehouses"})
    void exigePermisoAntesDeConsultarOEscribir(String operation) {
        actor = new RequestActor(42L, "buyer", "Compras", Set.of());
        assertThatThrownBy(() -> invoke(operation)).isInstanceOf(ForbiddenException.class);
        verifyNoInteractions(store, stock);
    }

    @ParameterizedTest
    @ValueSource(strings = {"COMPRAS.VER", "COMPRAS.GESTIONAR", "COMPRAS.RECIBIR"})
    void consultasAceptanCualquieraDeLosTresPermisos(String permission) {
        actor = new RequestActor(42L, "buyer", "Compras", Set.of(permission));
        orders.stats();
        verify(store).stats(42L, TODAY);
        verifyNoInteractions(stock);
    }

    @Test
    void gestionarNoPermiteRecibirYRecibirNoPermiteEditar() {
        actor = new RequestActor(42L, "buyer", "Compras", Set.of("COMPRAS.GESTIONAR"));
        assertThatThrownBy(() -> orders.receive(1L, receipt(4, 4))).isInstanceOf(ForbiddenException.class);
        actor = new RequestActor(42L, "buyer", "Compras", Set.of("COMPRAS.RECIBIR"));
        assertThatThrownBy(() -> orders.update(1L, draft(4))).isInstanceOf(ForbiddenException.class);
        verifyNoInteractions(store, stock);
    }

    @Test
    void crearConservaCostoPactadoFechaEsperadaYAuditoria() {
        current = Status.DRAFT;
        when(store.insertOrder(anyLong(), any(), anyLong(), any(), any(), any(), any(), any(), any())).thenReturn(1L);

        orders.create(draft(null));

        var supplier = new SupplierRef(2L, "Proveedor", "ACTIVE", "COP", 5, null);
        verify(store).insertOrder(42L, supplier, 3L, TODAY.plusDays(5), "nota", new BigDecimal("100.00"), "buyer", "Compras", NOW);
        verify(store).setOrderNumber(1L, PurchaseOrderRules.orderNumber(1L));
        verify(store).replaceLines(1L, List.of(new NewLine(11L, 22L, "SKU", "Producto", "PROV-SKU", 10, COST)));
        verify(store).addEvent(1L, "CREATE", null, "DRAFT", null, "buyer", "Compras", NOW);
        verifyNoInteractions(stock);
    }

    @Test
    void editarBloqueaYRespetaLaVersion() {
        current = Status.DRAFT;
        when(store.updateOrder(eq(1L), eq(4), eq(2L), eq(3L), isNull(), eq("nota"), any(), eq(NOW))).thenReturn(true);
        orders.update(1L, draft(4));
        verify(store).find(42L, 1L, true);
        verify(store).replaceLines(eq(1L), anyList());
        verify(store).addEvent(1L, "EDIT", "DRAFT", "DRAFT", null, "buyer", "Compras", NOW);
    }

    @Test
    void versionObsoletaNoReemplazaLineasNiEscribeStock() {
        current = Status.DRAFT;
        assertThatThrownBy(() -> orders.update(1L, draft(3))).isInstanceOf(ConflictException.class);
        verify(store, never()).replaceLines(anyLong(), anyList());
        verifyNoInteractions(stock);
    }

    @Test
    void envioConservaTransicionYRechazaProveedorBloqueado() {
        current = Status.DRAFT;
        assertThat(orders.send(1L, new StatusRequest(null, 4)).summary().status()).isEqualTo("SENT");
        verify(store).setStatus(1L, 4, "SENT", null, true, false, NOW);
        current = Status.DRAFT;
        when(store.supplier(2L)).thenReturn(Optional.of(new SupplierRef(2L, "Proveedor", "BLOCKED", "COP", 5, null)));
        assertThatThrownBy(() -> orders.send(1L, new StatusRequest(null, 4)))
                .isInstanceOf(PurchaseOrderRules.PurchaseRuleViolation.class);
    }

    @Test
    void cancelarSinRecepcionesConservaMotivoYEvento() {
        orders.cancel(1L, new StatusRequest("  No se necesita  ", 4));
        verify(store).setStatus(1L, 4, "CANCELLED", "No se necesita", false, true, NOW);
        verify(store).addEvent(1L, "CANCEL", "SENT", "CANCELLED", "No se necesita", "buyer", "Compras", NOW);
    }

    @Test
    void cancelarConRecepcionesNoSePermite() {
        when(store.hasReceipts(1L)).thenReturn(true);
        assertThatThrownBy(() -> orders.cancel(1L, new StatusRequest("motivo", 4)))
                .isInstanceOf(PurchaseOrderRules.PurchaseRuleViolation.class);
        verify(store, never()).setStatus(anyLong(), anyInt(), anyString(), any(), anyBoolean(), anyBoolean(), any());
    }

    @Test
    void cerrarSoloUnaRecepcionParcial() {
        current = Status.PARTIALLY_RECEIVED;
        assertThat(orders.close(1L, new StatusRequest("faltante", 4)).summary().status()).isEqualTo("CLOSED");
        verify(store).setStatus(1L, 4, "CLOSED", "faltante", false, true, NOW);
    }

    @ParameterizedTest
    @ValueSource(ints = {4, 10})
    void recepcionParcialOTotalMantieneOrdenYEntradaDeStock(int quantity) {
        when(store.insertReceipt(anyLong(), anyLong(), anyLong(), any(), any(), anyInt(), any(), any(), any())).thenReturn(77L);
        String next = quantity == 10 ? "RECEIVED" : "PARTIALLY_RECEIVED";
        assertThat(orders.receive(1L, receipt(quantity, 4)).summary().status()).isEqualTo(next);
        var ordered = inOrder(store, stock);
        ordered.verify(store).find(42L, 1L, true);
        ordered.verify(store).insertReceipt(42L, 1L, 3L, "REF", "nota", quantity, "buyer", "Compras", NOW);
        ordered.verify(store).insertReceiptLine(77L, 9L, quantity);
        ordered.verify(store).addReceived(9L, quantity);
        ordered.verify(stock).receive(77L, PurchaseOrderRules.receiptNumber(77L), 3L,
                List.of(new PurchaseStockEntry.Entry(22L, 11L, quantity, COST)));
        ordered.verify(store).setStatus(1L, 4, next, null, false, quantity == 10, NOW);
    }

    @Test
    void recepcionDuplicadaOVersionObsoletaNoTocaStock() {
        assertThatThrownBy(() -> orders.receive(1L, new ReceiveRequest(null, null,
                List.of(new ReceiveLine(9L, 1), new ReceiveLine(9L, 2)), 4)))
                .isInstanceOf(PurchaseOrderRules.PurchaseRuleViolation.class);
        assertThatThrownBy(() -> orders.receive(1L, receipt(4, 3))).isInstanceOf(ConflictException.class);
        verifyNoInteractions(stock);
        verify(store, never()).insertReceipt(anyLong(), anyLong(), anyLong(), any(), any(), anyInt(), any(), any(), any());
    }

    @ParameterizedTest
    @ValueSource(strings = {" open ", "overdue", "sent", ""})
    void buscarNormalizaEstadoYConservaEmpresaFechaYFiltros(String status) {
        var page = PageRequest.of(2, 20);
        String normalized = status.isBlank() ? null : status.trim().toUpperCase(Locale.ROOT);
        when(store.search(42L, normalized, 2L, "texto", TODAY, page)).thenReturn(Page.empty(page));
        assertThat(orders.search(status, 2L, "texto", page).getPageable()).isEqualTo(page);
        verify(store).search(42L, normalized, 2L, "texto", TODAY, page);
    }

    @Test
    void estadoInvalidoYOrdenDeOtraEmpresaSeRechazan() {
        assertThatThrownBy(() -> orders.search("invalid", null, null, PageRequest.of(0, 20)))
                .isInstanceOf(PurchaseOrderRules.PurchaseRuleViolation.class);
        actor = new RequestActor(99L, "other", "Otro", Set.of("COMPRAS.VER"));
        assertThatThrownBy(() -> orders.get(1L)).isInstanceOf(com.essenza.draco.shared.exceptions.NotFoundException.class);
        verify(store).find(99L, 1L, false);
    }

    @Test
    void detalleRecalculaVencimientoYAccionesConElRelojFijo() {
        var detail = orders.get(1L);
        assertThat(detail.summary().overdue()).isTrue();
        assertThat(detail.actions()).containsExactly("CANCEL", "RECEIVE");
        verify(store).find(42L, 1L, false);
    }

    @Test
    void opcionesDeleganSinTocarStock() {
        when(store.supplierOptions()).thenReturn(List.of(new SupplierOptionDto(2L, "Proveedor", "ACTIVE", 5, null)));
        when(store.warehouseOptions()).thenReturn(List.of(new OptionDto(3L, "Bodega")));
        assertThat(orders.supplierOptions()).hasSize(1);
        assertThat(orders.warehouseOptions()).hasSize(1);
        assertThat(orders.supplierProducts(2L)).hasSize(1);
        verifyNoInteractions(stock);
    }

    @Test
    void sugerenciasAgrupanProveedorYSinProveedorYDescuentanLoQueViene() {
        when(store.lowStock(42L, 3L, 501)).thenReturn(List.of(low(11L, 0), low(12L, 0), low(13L, 100)));
        when(store.supplierCandidates(anyCollection())).thenReturn(Map.of(11L,
                List.of(new SupplierCandidate(2L, "Proveedor", 5, new BigDecimal("500"), "P", COST, 1, true))));
        var result = orders.suggestions(3L);
        assertThat(result.lowStockSkus()).isEqualTo(3);
        assertThat(result.coveredByOpenOrders()).isEqualTo(1);
        assertThat(result.groups()).hasSize(1);
        assertThat(result.groups().getFirst().belowMinimumAmount()).isTrue();
        assertThat(result.withoutSupplier()).hasSize(1);
        assertThat(result.truncated()).isFalse();
    }

    @Test
    void sugerenciasSeLimitanA500SinPerderElIndicadorDeTruncado() {
        when(store.lowStock(42L, null, 501)).thenReturn(Collections.nCopies(501, low(11L, 0)));
        when(store.supplierCandidates(anyCollection())).thenReturn(Map.of());
        var result = orders.suggestions(null);
        assertThat(result.truncated()).isTrue();
        assertThat(result.lowStockSkus()).isEqualTo(500);
        assertThat(result.withoutSupplier().getFirst().lines()).hasSize(500);
    }

    private void invoke(String operation) {
        switch (operation) {
            case "create" -> orders.create(draft(null));
            case "update" -> orders.update(1L, draft(4));
            case "send" -> orders.send(1L, new StatusRequest(null, 4));
            case "cancel" -> orders.cancel(1L, new StatusRequest("motivo", 4));
            case "close" -> orders.close(1L, new StatusRequest("motivo", 4));
            case "receive" -> orders.receive(1L, receipt(4, 4));
            case "get" -> orders.get(1L);
            case "search" -> orders.search(null, null, null, PageRequest.of(0, 20));
            case "stats" -> orders.stats();
            case "suppliers" -> orders.supplierOptions();
            case "products" -> orders.supplierProducts(2L);
            case "suggestions" -> orders.suggestions(null);
            case "warehouses" -> orders.warehouseOptions();
            default -> throw new IllegalArgumentException(operation);
        }
    }

    private SaveOrderRequest draft(Integer version) {
        return new SaveOrderRequest(2L, 3L, null, " nota ", List.of(new LineRequest(11L, 10, null)), version);
    }

    private ReceiveRequest receipt(int qty, int version) {
        return new ReceiveRequest(" REF ", " nota ", List.of(new ReceiveLine(9L, qty)), version);
    }

    private LineDto line() {
        return new LineDto(9L, 11L, 22L, "SKU", "Producto", "P", 10, 0, 10, COST, new BigDecimal("100.00"));
    }

    private OrderRow row() {
        var summary = new OrderSummaryDto(1L, "OC-1", 2L, "Proveedor", 3L, "Bodega", current.name(), TODAY.minusDays(1),
                false, new BigDecimal("100.00"), 10, 0, NOW);
        return new OrderRow(summary, "COP", null, null, null, null, 4, "Compras");
    }

    private LowStockRow low(long sku, int onOrder) {
        return new LowStockRow(sku, 22L, "SKU", "Producto", 3L, "Bodega", 1, 0, 5, onOrder, COST);
    }
}
