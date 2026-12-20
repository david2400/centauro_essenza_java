package com.essenza.draco.modules.bookings.application.services.storefront;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.BookRequest;
import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.BookingCheckoutDto;
import com.essenza.draco.modules.bookings.application.input.storefront.BookAppointmentUseCase;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore;
import com.essenza.draco.modules.bookings.application.output.repository.BookingStore.NewBooking;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore.Location;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore.ServiceProduct;
import com.essenza.draco.modules.bookings.domain.model.BookingRuleViolation;
import com.essenza.draco.modules.bookings.domain.model.ServiceSetup;
import com.essenza.draco.modules.bookings.domain.model.SlotPlanner;
import com.essenza.draco.modules.bookings.domain.model.SlotPlanner.Slot;
import com.essenza.draco.shared.common.sales.StorefrontCheckout;
import com.essenza.draco.shared.common.sales.StorefrontCheckout.Placed;
import com.essenza.draco.shared.exceptions.ConflictException;

/**
 * Separa el horario y abre la compra; 409 si alguien lo tomó primero. El comprador paga como cualquier compra
 * (mismo límite de intentos, comprador validado, enlace privado y link de pago), con retiro en la sede del servicio
 * y sin envío.
 */
@Service
@Transactional
public class BookAppointmentService implements BookAppointmentUseCase {

    private final StorefrontCheckout store;
    private final ServiceCatalogStore catalog;
    private final BookingStore bookings;
    private final StorefrontBookingSupport support;

    public BookAppointmentService(StorefrontCheckout store, ServiceCatalogStore catalog, BookingStore bookings,
                                  StorefrontBookingSupport support) {
        this.store = store;
        this.catalog = catalog;
        this.bookings = bookings;
        this.support = support;
    }

    @Override
    public BookingCheckoutDto book(String slugOrId, BookRequest request, String clientKey) {
        long company = store.storeCompany();
        BookingRuleViolation.check(request != null && request.startsAt() != null, "Elige la fecha y la hora de tu cita.");
        ServiceProduct product = catalog.publishedProduct(slugOrId).orElseThrow(StorefrontBookingSupport::notFound);
        BookingRuleViolation.check(product.skuId() != null, "Este servicio no tiene precio publicado.");
        ServiceSetup setup = catalog.lockSetup(product.productId()).filter(ServiceSetup::active)
                .orElseThrow(StorefrontBookingSupport::notFound);
        Instant now = support.clock().instant();
        Instant start = request.startsAt().truncatedTo(ChronoUnit.MINUTES);
        Instant end = start.plus(setup.durationMinutes(), ChronoUnit.MINUTES);
        var taken = bookings.taken(product.productId(), start, end, now.minus(support.hold()), null);
        Slot slot = SlotPlanner.find(setup, request.startsAt(), now, support.zone(), taken)
                .orElseThrow(() -> new ConflictException("Ese horario ya no está disponible. Elige otro."));
        Location location = catalog.location(setup.storeId())
                .orElseThrow(() -> new ConflictException("La sede de este servicio no está disponible."));
        String notes = StorefrontBookingSupport.clip(request.notes(), 500);
        String deliveryNote = "Cita: " + StorefrontBookingSupport.WHEN.format(slot.start().atZone(support.zone()))
                + (notes == null ? "" : " · " + notes);

        var b = request.buyer();
        StorefrontCheckout.Buyer buyer = b == null ? null : new StorefrontCheckout.Buyer(b.name(), b.docType(), b.docNumber(), b.email(), b.phone());
        Placed placed = store.pickupOrder(new StorefrontCheckout.PickupOrder(buyer, request.acceptTerms(), request.paymentMethodId(),
                product.skuId(), location.storeId(), LocalDate.ofInstant(slot.start(), support.zone()), deliveryNote, notes), clientKey);
        bookings.insert(new NewBooking(company, product.productId(), product.skuId(), placed.orderId(), placed.purchaseId(), location.storeId(),
                slot.start(), slot.end(), StorefrontBookingSupport.clip(placed.customerName(), 200), notes, now));
        return new BookingCheckoutDto(placed.token(), placed.purchaseNumber(), placed.total(), placed.checkoutUrl());
    }
}
