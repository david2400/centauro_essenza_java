package com.essenza.draco.modules.bookings.application.services.panel;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.AgendaItemDto;
import com.essenza.draco.modules.bookings.application.input.panel.FindBookingAgendaUseCase;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore.BookingRow;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore;
import com.essenza.draco.modules.bookings.domain.model.BookingRuleViolation;
import com.essenza.draco.modules.bookings.domain.model.ServiceSetup;
import com.essenza.draco.modules.bookings.domain.model.SlotPlanner;
import com.essenza.draco.modules.bookings.domain.model.SlotPlanner.Taken;
import com.essenza.draco.shared.security.RequestActor;

/** Citas entre dos fechas (máximo 62 días), opcionalmente de un servicio. VENTAS.VER o VENTAS.GESTIONAR. */
@Service
@Transactional(readOnly = true)
public class FindBookingAgendaService implements FindBookingAgendaUseCase {

    private final ServiceCatalogStore catalog;
    private final BookingStore bookings;
    private final BookingPanelSupport support;

    public FindBookingAgendaService(ServiceCatalogStore catalog, BookingStore bookings, BookingPanelSupport support) {
        this.catalog = catalog;
        this.bookings = bookings;
        this.support = support;
    }

    @Override
    public List<AgendaItemDto> agenda(Instant from, Instant to, Long productId) {
        RequestActor actor = support.actors().current().requireAny(BookingPanelSupport.SALES_VIEW, BookingPanelSupport.SALES_MANAGE);
        BookingRuleViolation.check(from != null && to != null && to.isAfter(from), "Indica el rango de fechas.");
        BookingRuleViolation.check(Duration.between(from, to).toDays() <= BookingPanelSupport.MAX_AGENDA_DAYS,
                "La agenda se consulta de a " + BookingPanelSupport.MAX_AGENDA_DAYS + " días.");
        List<BookingRow> rows = bookings.agenda(actor.companyId(), from, to, productId);
        Map<Long, Integer> capacity = new HashMap<>();
        Instant heldSince = support.clock().instant().minus(support.hold());
        return rows.stream().map(r -> {
            int cap = capacity.computeIfAbsent(r.productId(), id -> catalog.setup(id).map(ServiceSetup::capacity).orElse(1));
            boolean blocks = BookingPanelSupport.blocks(r, heldSince);
            List<Taken> others = rows.stream().filter(o -> o.id() != r.id() && o.productId() == r.productId()
                    && BookingPanelSupport.blocks(o, heldSince))
                    .map(o -> new Taken(o.start(), o.end())).toList();
            boolean overbooked = blocks && SlotPlanner.left(cap, r.start(), r.end(), others) == 0;
            return new AgendaItemDto(r.id(), r.productId(), r.productName(), r.start(), r.end(), r.status(), r.customerName(), r.notes(),
                    r.orderNumber(), r.purchaseNumber(), r.orderState(), r.storeName(), overbooked);
        }).toList();
    }
}
