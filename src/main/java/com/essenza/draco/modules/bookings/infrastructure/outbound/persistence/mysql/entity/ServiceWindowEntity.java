package com.essenza.draco.modules.bookings.infrastructure.outbound.persistence.mysql.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;

/** Tabla {@code service_windows}: franjas semanales de atención ({@code weekday} 1 = lunes … 7 = domingo). */
@Getter
@Entity
@Table(name = "service_windows", indexes = @Index(name = "ix_service_windows_product", columnList = "product_id"))
public class ServiceWindowEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "product_id", columnDefinition = "bigint not null")
    private Long productId;

    @Column(name = "weekday", columnDefinition = "tinyint not null")
    private Integer weekday;

    @Column(name = "start_time", columnDefinition = "time not null")
    private java.time.LocalTime startTime;

    @Column(name = "end_time", columnDefinition = "time not null")
    private java.time.LocalTime endTime;
}
