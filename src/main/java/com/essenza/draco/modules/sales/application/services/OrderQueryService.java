package com.essenza.draco.modules.sales.application.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.order.OrderDto;
import com.essenza.draco.modules.sales.application.input.order.DeleteOrderUseCase;
import com.essenza.draco.modules.sales.application.input.order.SearchOrdersByFilterUseCase;
import com.essenza.draco.modules.sales.application.services.order.BulkDeleteOrdersService;
import com.essenza.draco.modules.sales.application.services.order.SearchOrdersService;
import com.essenza.draco.shared.common.domain.dto.BulkOperationResult;
import com.essenza.draco.shared.common.domain.dto.PageResponse;

/**
 * Fachada de las consultas de órdenes: delega cada operación en su servicio especializado.
 * En producción Spring inyecta los servicios por operación, que llevan las anotaciones transaccionales.
 */
@Service
public class OrderQueryService {

    private final SearchOrdersService searchService;
    private final BulkDeleteOrdersService bulkDeleteService;

    @Autowired
    public OrderQueryService(SearchOrdersService searchService, BulkDeleteOrdersService bulkDeleteService) {
        this.searchService = searchService;
        this.bulkDeleteService = bulkDeleteService;
    }

    /** Constructor crudo para las pruebas: compone los servicios sin transacciones. */
    public OrderQueryService(DeleteOrderUseCase deleteOrder, SearchOrdersByFilterUseCase searchByFilter) {
        this.searchService = new SearchOrdersService(searchByFilter);
        this.bulkDeleteService = new BulkDeleteOrdersService(deleteOrder);
    }

    public PageResponse<OrderDto> search(String query, String state, Pageable pageable) {
        return searchService.search(query, state, pageable);
    }

    /** Elimina una orden validando las reglas de negocio. */
    public void deleteChecked(Long id) {
        bulkDeleteService.deleteChecked(id);
    }

    public BulkOperationResult deleteAll(List<Long> ids) {
        return bulkDeleteService.deleteAll(ids);
    }
}
