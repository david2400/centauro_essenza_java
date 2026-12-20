package com.essenza.draco.modules.bookings.application.services.panel;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.bookings.domain.dto.BookingDtos.SetupDto;
import com.essenza.draco.modules.bookings.application.input.panel.FindServiceSetupUseCase;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore;
import com.essenza.draco.modules.bookings.application.output.repository.ServiceCatalogStore.ServiceProduct;

/** Agenda del servicio (si no está configurada, valores sugeridos). VENTAS.VER o VENTAS.GESTIONAR. */
@Service
@Transactional(readOnly = true)
public class FindServiceSetupService implements FindServiceSetupUseCase {

    private final ServiceCatalogStore catalog;
    private final BookingPanelSupport support;

    public FindServiceSetupService(ServiceCatalogStore catalog, BookingPanelSupport support) {
        this.catalog = catalog;
        this.support = support;
    }

    @Override
    public SetupDto setup(long productId) {
        support.actors().current().requireAny(BookingPanelSupport.SALES_VIEW, BookingPanelSupport.SALES_MANAGE);
        ServiceProduct product = support.product(productId);
        return catalog.setup(productId).map(s -> BookingPanelSupport.dto(product, s))
                .orElseGet(() -> new SetupDto(productId, product.name(), false, false, 60, 0, 1, 120, 30, null, List.of(), List.of()));
    }
}
