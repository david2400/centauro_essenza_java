package com.essenza.draco.modules.inventory.application.services.purchase;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.LineRequest;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OrderDetailDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.OrderSummaryDto;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.SaveOrderRequest;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.StatusRequest;
import com.essenza.draco.modules.inventory.application.dto.purchase.PurchaseOrderDtos.SupplierProductDto;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore.NewLine;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore.OrderRow;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore.SkuInfo;
import com.essenza.draco.modules.inventory.application.output.repository.PurchaseOrderStore.SupplierRef;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules.Line;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules.PurchaseRuleViolation;
import com.essenza.draco.modules.inventory.domain.model.purchase.PurchaseOrderRules.Status;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

@Component
public class PurchaseOrderSupport {

    public static final String VIEW = "COMPRAS.VER";
    public static final String MANAGE = "COMPRAS.GESTIONAR";
    public static final String RECEIVE = "COMPRAS.RECIBIR";
    static final ZoneId ZONE = ZoneId.of("America/Bogota");

    private final PurchaseOrderStore store;
    private final ActorProvider actors;
    private final Clock clock;

    @Autowired
    public PurchaseOrderSupport(PurchaseOrderStore store, ActorProvider actors) {
        this(store, actors, Clock.system(ZONE));
    }

    /** Para pruebas: reloj fijo. */
    public PurchaseOrderSupport(PurchaseOrderStore store, ActorProvider actors, Clock clock) {
        this.store = store;
        this.actors = actors;
        this.clock = clock;
    }

    Clock clock() {
        return clock;
    }

    RequestActor require(String permission) {
        return actors.current().require(permission);
    }

    // ── Apoyo ─────────────────────────────────────────────────────────────

    record Draft(SupplierRef supplier, List<Line> lines, List<NewLine> newLines) {
    }

    /** Proveedor activo, bodega activa, SKU existentes y costo (el escrito o el pactado con el proveedor). */
    Draft draft(SaveOrderRequest request) {
        violation(request != null && request.supplierId() != null, "Elige el proveedor.");
        violation(request.warehouseId() != null, "Elige la bodega destino.");
        SupplierRef supplier = store.supplier(request.supplierId())
                .orElseThrow(() -> new NotFoundException("No se encontró el proveedor " + request.supplierId() + "."));
        violation("ACTIVE".equals(supplier.status()), "El proveedor " + supplier.name() + " no está activo.");
        store.activeWarehouse(request.warehouseId())
                .orElseThrow(() -> new NotFoundException("La bodega " + request.warehouseId() + " no existe o está inactiva."));
        violation(request.lines() != null && !request.lines().isEmpty(), "Agrega al menos un producto a la orden.");
        Map<Long, SupplierProductDto> catalog = store.supplierProducts(supplier.id());
        List<Line> requested = new ArrayList<>();
        for (LineRequest line : request.lines()) {
            violation(line != null && line.skuId() != null, "Cada línea necesita su SKU.");
            BigDecimal cost = line.unitCost() != null ? line.unitCost()
                    : catalog.containsKey(line.skuId()) ? catalog.get(line.skuId()).unitCost() : null;
            violation(cost != null, "Indica el costo del SKU " + line.skuId() + " (el proveedor no tiene uno pactado).");
            requested.add(new Line(line.skuId(), line.quantity() == null ? 0 : line.quantity(), cost));
        }
        List<Line> lines = PurchaseOrderRules.checkLines(requested);
        Map<Long, SkuInfo> skus = store.skus(lines.stream().map(Line::skuId).toList());
        List<NewLine> newLines = new ArrayList<>();
        for (Line line : lines) {
            SkuInfo sku = skus.get(line.skuId());
            if (sku == null) {
                throw new NotFoundException("No se encontró el SKU " + line.skuId() + ".");
            }
            SupplierProductDto item = catalog.get(line.skuId());
            newLines.add(new NewLine(sku.skuId(), sku.productId(), sku.code(), sku.name(), item == null ? null : item.supplierCode(),
                    line.quantity(), line.unitCost()));
        }
        return new Draft(supplier, lines, newLines);
    }

    OrderDetailDto transition(RequestActor actor, OrderRow row, StatusRequest request, Status next, String action, String reason,
                              boolean sent, boolean closed) {
        Instant now = clock.instant();
        long id = row.summary().id();
        if (!store.setStatus(id, lock(row, request == null ? null : request.lockVersion()), next.name(), reason, sent, closed, now)) {
            throw stale();
        }
        store.addEvent(id, action, status(row).name(), next.name(), reason, actor.userId(), actor.displayName(), now);
        return detail(actor, id);
    }

    OrderDetailDto detail(RequestActor actor, long id) {
        OrderRow r = load(actor, id, false);
        Status status = status(r);
        List<String> actions = new ArrayList<>();
        if (actor.has(MANAGE)) {
            if (status == Status.DRAFT) {
                actions.add("EDIT");
                actions.add("SEND");
            }
            if (status == Status.DRAFT || status == Status.SENT) {
                actions.add("CANCEL");
            }
            if (status == Status.PARTIALLY_RECEIVED) {
                actions.add("CLOSE");
            }
        }
        if (actor.has(RECEIVE) && status.receivable()) {
            actions.add("RECEIVE");
        }
        OrderSummaryDto o = r.summary();
        // Vencida según el reloj del servicio (zona de la tienda).
        OrderSummaryDto s = new OrderSummaryDto(o.id(), o.number(), o.supplierId(), o.supplierName(), o.warehouseId(), o.warehouseName(),
                o.status(), o.expectedDate(), status.receivable() && o.expectedDate() != null && o.expectedDate().isBefore(LocalDate.now(clock)),
                o.total(), o.orderedUnits(), o.receivedUnits(), o.createdAt());
        return new OrderDetailDto(s, r.currency(), r.notes(), r.statusReason(), r.sentAt(), r.closedAt(), r.lockVersion(),
                r.createdByName(), store.lines(id), store.receipts(id), store.events(id), actions);
    }

    RequestActor view() {
        return actors.current().requireAny(VIEW, MANAGE, RECEIVE);
    }

    OrderRow load(RequestActor actor, long id, boolean forUpdate) {
        return store.find(actor.companyId(), id, forUpdate)
                .orElseThrow(() -> new NotFoundException("No se encontró la orden de compra " + id + "."));
    }

    static Status status(OrderRow row) {
        return Status.valueOf(row.summary().status());
    }

    static int lock(OrderRow row, Integer requested) {
        violation(requested != null, "Falta lock_version.");
        if (requested != row.lockVersion()) {
            throw stale();
        }
        return requested;
    }

    static ConflictException stale() {
        return new ConflictException("Otra persona modificó la orden de compra. Recarga para ver los cambios.");
    }

    static void violation(boolean ok, String message) {
        if (!ok) {
            throw new PurchaseRuleViolation(message);
        }
    }

    static String clip(String value, int max) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String text = value.trim();
        return text.length() > max ? text.substring(0, max) : text;
    }
}
