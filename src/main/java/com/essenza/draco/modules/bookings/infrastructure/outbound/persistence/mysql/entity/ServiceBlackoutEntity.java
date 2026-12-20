package com.essenza.draco.modules.bookings.infrastructure.outbound.persistence.mysql.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;

/** Tabla {@code service_blackouts}: días sin atención de un servicio. */
@Getter
@Entity
@Table(name = "service_blackouts", uniqueConstraints = @UniqueConstraint(name = "uk_service_blackouts", columnNames = {"product_id", "day"}))
public class ServiceBlackoutEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "product_id", columnDefinition = "bigint not null")
    private Long productId;

    @Column(name = "day", columnDefinition = "date not null")
    private java.time.LocalDate day;
}
