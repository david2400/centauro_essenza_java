package com.essenza.draco.modules.sales.application.services.dispatch;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.domain.dto.dispatch.DispatchDtos.DispatchRowDto;
import com.essenza.draco.modules.sales.application.output.repository.DispatchBoard;
import com.essenza.draco.modules.sales.application.output.repository.DispatchBoard.DispatchRow;
import com.essenza.draco.modules.sales.domain.model.dispatch.DispatchPromise;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Lógica compartida del tablero de despachos: vistas válidas, urgencia según la fecha límite y
 * límites del recálculo. Empresa y permisos salen del token (VENTAS.VER; calcular fechas pendientes,
 * VENTAS.GESTIONAR).
 */
@Service
public class DispatchSupport {

    static final ZoneId ZONE = ZoneId.of("America/Bogota");
    static final Set<String> VIEWS = Set.of("TO_SHIP", "OVERDUE", "DUE_TODAY", "IN_TRANSIT", "DELIVERED", "ALL");
    static final int BACKFILL_LIMIT = 500;

    final DispatchBoard board;
    final ActorProvider actors;
    final int ownHandlingDays;
    final Clock clock;

    public DispatchSupport(DispatchBoard board, ActorProvider actors,
                           @Value("${essenza.orders.handling-days:1}") int ownHandlingDays, Clock clock) {
        this.board = board;
        this.actors = actors;
        this.ownHandlingDays = ownHandlingDays;
        this.clock = clock;
    }

    static DispatchRowDto dto(DispatchRow r, LocalDate today) {
        boolean pending = "PAID".equals(r.state()) || "PROCESSING".equals(r.state()) || "READY".equals(r.state());
        DispatchPromise.Urgency urgency = DispatchPromise.urgency(r.shipBy(), today, pending);
        return new DispatchRowDto(r.orderId(), r.orderNumber(), r.state(), r.deliveryMethod(), r.purchaseId(),
                r.purchaseNumber(), r.sellerId(), r.sellerName(), r.thirdParty(), r.customerName(), r.shipCity(), r.total(),
                r.paidAt(), r.shipBy(), urgency.name(), pending ? DispatchPromise.daysLate(r.shipBy(), today) : 0,
                r.shippedAt(), r.deliveredAt(), r.carrierId(), r.carrierName(), r.trackingNumber(), r.consignment());
    }
}
