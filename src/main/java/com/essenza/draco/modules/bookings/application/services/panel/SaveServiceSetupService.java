package com.essenza.draco.modules.bookings.application.services.panel;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.SaveSetupRequest;
import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.SetupDto;
import com.essenza.draco.modules.bookings.application.input.panel.SaveServiceSetupUseCase;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore.ServiceProduct;
import com.essenza.draco.modules.bookings.domain.model.BookingRuleViolation;
import com.essenza.draco.modules.bookings.domain.model.ServiceSetup;
import com.essenza.draco.shared.security.RequestActor;

/** Convierte el producto en servicio con agenda o la cambia. VENTAS.GESTIONAR. */
@Service
@Transactional
public class SaveServiceSetupService implements SaveServiceSetupUseCase {

    private final ServiceCatalogStore catalog;
    private final BookingPanelSupport support;

    public SaveServiceSetupService(ServiceCatalogStore catalog, BookingPanelSupport support) {
        this.catalog = catalog;
        this.support = support;
    }

    @Override
    public SetupDto saveSetup(long productId, SaveSetupRequest request) {
        RequestActor actor = support.actors().current().require(BookingPanelSupport.SALES_MANAGE);
        ServiceProduct product = support.product(productId);
        BookingRuleViolation.check(request != null, "Faltan los datos de la agenda.");
        ServiceSetup setup = ServiceSetup.of(BookingPanelSupport.or(request.durationMinutes(), 60),
                BookingPanelSupport.or(request.bufferMinutes(), 0), BookingPanelSupport.or(request.capacity(), 1),
                BookingPanelSupport.or(request.leadMinutes(), 120), BookingPanelSupport.or(request.horizonDays(), 30),
                request.storeId(), Boolean.TRUE.equals(request.active()),
                BookingPanelSupport.windows(request.weekly()), request.blackouts());
        catalog.location(setup.storeId())
                .orElseThrow(() -> new BookingRuleViolation("La sede " + setup.storeId() + " no existe o está inactiva."));
        catalog.saveSetup(productId, setup, actor.displayName(), support.clock().instant());
        return BookingPanelSupport.dto(product, setup);
    }
}
