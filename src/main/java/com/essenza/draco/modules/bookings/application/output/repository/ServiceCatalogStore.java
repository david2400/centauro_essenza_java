package com.essenza.draco.modules.bookings.application.output.repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import com.essenza.draco.modules.bookings.domain.model.ServiceSetup;

/** Servicios del catálogo: su agenda ({@code service_offerings} y tablas hijas), el producto y la sede. */
public interface ServiceCatalogStore {

    Optional<ServiceSetup> setup(long productId);

    /** La agenda bloqueada hasta el fin de la transacción: dos reservas del mismo servicio no se cruzan. */
    Optional<ServiceSetup> lockSetup(long productId);

    void saveSetup(long productId, ServiceSetup setup, String actor, Instant at);

    Optional<ServiceProduct> product(long productId);

    /** Producto publicado (activo) por slug o id. */
    Optional<ServiceProduct> publishedProduct(String slugOrId);

    Optional<Location> location(long storeId);

    /** {@code skuId}: el SKU con el que se cobra (el primero activo). */
    record ServiceProduct(long productId, Long skuId, String name, String slug, BigDecimal price, String imageUrl) {
    }

    record Location(long storeId, String name, String address, String city) {
    }
}
