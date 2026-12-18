package com.essenza.draco.modules.inventory.application.services.purchase;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OptionDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OrderDetailDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OrderSummaryDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.ReceiveRequest;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.SaveOrderRequest;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.StatsDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.StatusRequest;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.SupplierOptionDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.SupplierProductDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.SuggestionsDto;
import com.essenza.draco.modules.inventory.application.input.purchase.*;

/**
 * Órdenes de compra a proveedores: borrador con los productos que surte el proveedor y su costo,
 * envío, recepciones parciales o totales en la bodega destino (suman al inventario propio) y
 * cierre. Permisos configurables: COMPRAS.VER, COMPRAS.GESTIONAR y COMPRAS.RECIBIR.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class PurchaseOrderService {

    public static final String VIEW = PurchaseOrderSupport.VIEW;
    public static final String MANAGE = PurchaseOrderSupport.MANAGE;
    public static final String RECEIVE = PurchaseOrderSupport.RECEIVE;

    private final CreatePurchaseOrderUseCase createOrder;
    private final UpdatePurchaseOrderUseCase updateOrder;
    private final SendPurchaseOrderUseCase sendOrder;
    private final CancelPurchaseOrderUseCase cancelOrder;
    private final ClosePurchaseOrderUseCase closeOrder;
    private final ReceivePurchaseOrderUseCase receiveOrder;
    private final FindPurchaseOrderByIdUseCase findOrder;
    private final SearchPurchaseOrdersUseCase searchOrders;
    private final GetPurchaseOrderStatsUseCase orderStats;
    private final FindPurchaseSuppliersUseCase suppliers;
    private final FindPurchaseSupplierProductsUseCase supplierProducts;
    private final SuggestPurchaseOrdersUseCase suggestions;
    private final FindPurchaseWarehousesUseCase warehouses;

    public OrderDetailDto create(SaveOrderRequest request) {
        return createOrder.create(request);
    }

    public OrderDetailDto update(long id, SaveOrderRequest request) {
        return updateOrder.update(id, request);
    }

    public OrderDetailDto send(long id, StatusRequest request) {
        return sendOrder.send(id, request);
    }

    public OrderDetailDto cancel(long id, StatusRequest request) {
        return cancelOrder.cancel(id, request);
    }

    public OrderDetailDto close(long id, StatusRequest request) {
        return closeOrder.close(id, request);
    }

    public OrderDetailDto receive(long id, ReceiveRequest request) {
        return receiveOrder.receive(id, request);
    }

    @Transactional(readOnly = true)
    public OrderDetailDto get(long id) {
        return findOrder.get(id);
    }

    @Transactional(readOnly = true)
    public Page<OrderSummaryDto> search(String status, Long supplierId, String q, Pageable pageable) {
        return searchOrders.search(status, supplierId, q, pageable);
    }

    @Transactional(readOnly = true)
    public StatsDto stats() {
        return orderStats.stats();
    }

    @Transactional(readOnly = true)
    public List<SupplierOptionDto> supplierOptions() {
        return suppliers.supplierOptions();
    }

    @Transactional(readOnly = true)
    public List<SupplierProductDto> supplierProducts(long supplierId) {
        return supplierProducts.supplierProducts(supplierId);
    }

    @Transactional(readOnly = true)
    public SuggestionsDto suggestions(Long warehouseId) {
        return suggestions.suggestions(warehouseId);
    }

    @Transactional(readOnly = true)
    public List<OptionDto> warehouseOptions() {
        return warehouses.warehouseOptions();
    }
}
