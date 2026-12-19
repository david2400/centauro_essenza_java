package com.essenza.draco.modules.shipping_logistics.dispatch.application.services.dispatch_product;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.shipping_logistics.dispatch.application.dto.dispatch_product.DispatchProductDto;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.input.dispatch_product.SearchDispatchProductsUseCase;
import com.essenza.draco.modules.shipping_logistics.dispatch.application.output.repository.DispatchProductRepository;
import com.essenza.draco.shared.common.domain.dto.PageResponse;

/** Búsqueda paginada de despachos (pantallas de administración). */
@Service
public class SearchDispatchProductsService implements SearchDispatchProductsUseCase {

    private final DispatchProductRepository repository;

    public SearchDispatchProductsService(DispatchProductRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DispatchProductDto> search(String query, Long orderId, String cityDestination, Pageable pageable) {
        return PageResponse.from(repository.search(query, orderId, cityDestination, pageable));
    }
}
