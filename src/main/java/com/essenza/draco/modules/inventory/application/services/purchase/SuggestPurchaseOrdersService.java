package com.essenza.draco.modules.inventory.application.services.purchase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.SuggestionGroupDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.SuggestionLineDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.SuggestionsDto;
import com.essenza.draco.modules.inventory.application.input.purchase.SuggestPurchaseOrdersUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore.LowStockRow;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore.SupplierCandidate;
import com.essenza.draco.modules.inventory.domain.model.purchase.ReorderPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class SuggestPurchaseOrdersService implements SuggestPurchaseOrdersUseCase {
    static final int SUGGESTION_LIMIT = 500;

    private final PurchaseOrderStore store;
    private final PurchaseOrderSupport support;

    private record GroupHead(LowStockRow row, SupplierCandidate supplier) {
    }

    /**
     * Sugerencia de compra desde el stock bajo: por bodega y proveedor sugerido (preferido o el de
     * menor costo), con la cantidad para reponer hasta el doble del mínimo menos lo que ya viene.
     */
    @Override
    public SuggestionsDto suggestions(Long warehouseId) {
        var actor = support.view();
        List<LowStockRow> rows = store.lowStock(actor.companyId(), warehouseId, SUGGESTION_LIMIT + 1);
        boolean truncated = rows.size() > SUGGESTION_LIMIT;
        if (truncated) {
            rows = rows.subList(0, SUGGESTION_LIMIT);
        }
        Map<Long, List<SupplierCandidate>> candidates = store.supplierCandidates(rows.stream().map(LowStockRow::skuId).distinct().toList());
        Map<String, List<SuggestionLineDto>> grouped = new java.util.LinkedHashMap<>();
        Map<String, GroupHead> heads = new HashMap<>();
        int covered = 0;
        for (LowStockRow row : rows) {
            int available = row.onHand() - row.reserved();
            SupplierCandidate pick = ReorderPolicy.pickSupplier(candidates.getOrDefault(row.skuId(), List.of())).orElse(null);
            int qty = ReorderPolicy.suggestedQuantity(available, row.minThreshold(), row.onOrder(), pick == null ? null : pick.minOrderQty());
            if (qty <= 0) {
                covered++;
                continue;
            }
            BigDecimal cost = pick == null ? null : pick.unitCost();
            String key = row.warehouseId() + ":" + (pick == null ? "-" : pick.supplierId());
            heads.putIfAbsent(key, new GroupHead(row, pick));
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(new SuggestionLineDto(row.skuId(), row.productId(), row.skuCode(),
                    row.productName(), pick == null ? null : pick.supplierCode(), row.onHand(), available, row.minThreshold(), row.onOrder(),
                    qty, cost, row.averageCost(), cost == null ? null : cost.multiply(BigDecimal.valueOf(qty))));
        }
        List<SuggestionGroupDto> groups = new ArrayList<>();
        List<SuggestionGroupDto> uncovered = new ArrayList<>();
        grouped.forEach((key, lines) -> {
            LowStockRow row = heads.get(key).row();
            SupplierCandidate pick = heads.get(key).supplier();
            if (pick == null) {
                uncovered.add(new SuggestionGroupDto(row.warehouseId(), row.warehouseName(), null, null, null, null, null, false, lines));
                return;
            }
            BigDecimal total = lines.stream().map(SuggestionLineDto::lineTotal).filter(java.util.Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            boolean below = pick.minOrderAmount() != null && total.compareTo(pick.minOrderAmount()) < 0;
            groups.add(new SuggestionGroupDto(row.warehouseId(), row.warehouseName(), pick.supplierId(), pick.supplierName(),
                    pick.leadTimeDays(), pick.minOrderAmount(), total, below, lines));
        });
        return new SuggestionsDto(rows.size(), covered, truncated, groups, uncovered);
    }
}
