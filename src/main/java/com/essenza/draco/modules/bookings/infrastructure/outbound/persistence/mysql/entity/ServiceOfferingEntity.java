package com.essenza.draco.modules.bookings.infrastructure.outbound.persistence.mysql.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

/** Tabla {@code service_offerings}: un producto que es servicio con agenda. La lee y escribe {@code ServiceCatalogJdbcStore}. */
@Getter
@Entity
@Table(name = "service_offerings")
public class ServiceOfferingEntity {

    @Id
    @Column(name = "product_id")
    private Long productId;

    @Column(name = "duration_minutes", columnDefinition = "int not null")
    private Integer durationMinutes;

    @Column(name = "buffer_minutes", columnDefinition = "int not null default 0")
    private Integer bufferMinutes;

    @Column(name = "capacity", columnDefinition = "int not null default 1")
    private Integer capacity;

    @Column(name = "lead_minutes", columnDefinition = "int not null default 0")
    private Integer leadMinutes;

    @Column(name = "horizon_days", columnDefinition = "int not null default 30")
    private Integer horizonDays;

    @Column(name = "store_id", columnDefinition = "bigint not null")
    private Long storeId;

    @Column(name = "active", columnDefinition = "bit(1) not null default 0")
    private Boolean active;

    @Column(name = "updated_at", columnDefinition = "datetime(6) not null")
    private java.time.LocalDateTime updatedAt;

    @Column(name = "updated_by", columnDefinition = "varchar(120)")
    private String updatedBy;
}
