package com.essenza.draco.modules.inventory.application.services.stock;

import com.essenza.draco.modules.inventory.application.dto.StockItemDto;
import com.essenza.draco.modules.inventory.application.input.stock.FindStockUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.StockItemRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FindStockService implements FindStockUseCase {

    private final StockItemRepository stockItems;

    @Override
    @Transactional(readOnly = true)
    public List<StockItemDto> find(Long skuId, Long productId, Long warehouseId) {
        return stockItems.find(skuId, productId, warehouseId);
    }
}
