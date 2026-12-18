package com.essenza.draco.modules.inventory.application.services.purchase;

import static com.essenza.draco.modules.inventory.application.services.purchase.PurchaseOrderSupport.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.LineDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OrderDetailDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.ReceiveLine;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.ReceiveRequest;
import com.essenza.draco.modules.inventory.application.input.purchase.ReceivePurchaseOrderUseCase;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseStockEntry;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules.Pending;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class ReceivePurchaseOrderService implements ReceivePurchaseOrderUseCase {
    private final PurchaseOrderStore store;
    private final PurchaseStockEntry stock;
    private final PurchaseOrderSupport support;

    /** Recepción en la bodega destino: suma al inventario y deja la orden recibida en parte o completa. */
    @Override
    public OrderDetailDto receive(long id, ReceiveRequest request) {
        var actor = support.require(RECEIVE);
        violation(request != null && request.lines() != null, "Indica las cantidades recibidas.");
        var row = support.load(actor, id, true);
        List<LineDto> lines = store.lines(id);
        Map<Long, Integer> receiving = new HashMap<>();
        for (ReceiveLine line : request.lines()) {
            violation(line != null && line.lineId() != null, "Cada cantidad debe indicar su línea.");
            violation(receiving.put(line.lineId(), line.quantity() == null ? 0 : line.quantity()) == null,
                    "La línea " + line.lineId() + " está repetida.");
        }
        Status next = PurchaseOrderRules.checkReceive(status(row), lines.stream()
                .map(l -> new Pending(l.id(), l.skuCode() != null ? l.skuCode() : "SKU " + l.skuId(), l.quantity(), l.received()))
                .toList(), receiving);
        int lockVersion = lock(row, request.lockVersion());
        Instant now = support.clock().instant();
        long warehouseId = row.summary().warehouseId();
        int units = receiving.values().stream().mapToInt(Integer::intValue).sum();
        long receiptId = store.insertReceipt(actor.companyId(), id, warehouseId, clip(request.reference(), 80), clip(request.notes(), 500),
                units, actor.userId(), actor.displayName(), now);
        String receiptNumber = PurchaseOrderRules.receiptNumber(receiptId);
        store.setReceiptNumber(receiptId, receiptNumber);
        List<PurchaseStockEntry.Entry> entries = new ArrayList<>();
        for (LineDto line : lines) {
            int qty = receiving.getOrDefault(line.id(), 0);
            if (qty > 0) {
                store.insertReceiptLine(receiptId, line.id(), qty);
                store.addReceived(line.id(), qty);
                entries.add(new PurchaseStockEntry.Entry(line.productId(), line.skuId(), qty, line.unitCost()));
            }
        }
        stock.receive(receiptId, receiptNumber, warehouseId, entries);
        if (!store.setStatus(id, lockVersion, next.name(), null, false, next == Status.RECEIVED, now)) {
            throw stale();
        }
        store.addEvent(id, "RECEIVE", status(row).name(), next.name(), receiptNumber + " · " + units + " u.", actor.userId(),
                actor.displayName(), now);
        return support.detail(actor, id);
    }
}
