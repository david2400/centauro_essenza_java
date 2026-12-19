package com.essenza.draco.modules.catalog.application.services.lookup;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.catalog.application.dto.lookup.SkuLookupDto;
import com.essenza.draco.modules.catalog.application.output.repository.CatalogLookupQuery;
import com.essenza.draco.shared.common.inventory.StockQuery;

/**
 * Lógica compartida de los lookup del catálogo: estados válidos de producto y existencias por
 * SKU (en mano y disponible) de la bodega pedida.
 */
@Service
public class CatalogLookupSupport {

    static final Set<String> STATUSES = Set.of("DRAFT", "ACTIVE", "INACTIVE", "ARCHIVED");

    final CatalogLookupQuery query;
    final StockQuery stock;

    public CatalogLookupSupport(CatalogLookupQuery query, StockQuery stock) {
        this.query = query;
        this.stock = stock;
    }

    List<SkuLookupDto> withStock(List<SkuLookupDto> found, Long warehouseId) {
        if (found.isEmpty()) {
            return found;
        }
        List<Long> ids = found.stream().map(SkuLookupDto::skuId).toList();
        Map<Long, Integer> onHand = stock.onHandBySku(ids, warehouseId);
        Map<Long, Integer> available = stock.availableBySku(ids, warehouseId);
        return found.stream()
                .map(s -> s.withStock(onHand.getOrDefault(s.skuId(), 0), available.getOrDefault(s.skuId(), 0)))
                .toList();
    }
}
