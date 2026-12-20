package com.essenza.draco.modules.bookings.infrastructure.outbound.persistence.mysql.entity;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;

/**
 * Tabla {@code service_bookings}: citas, cada una pagada con una orden (retiro en la sede). Fechas en UTC. La escribe y
 * la lee {@code BookingJdbcStore}; esta clase solo declara el esquema.
 */
@Getter
@Entity
@Table(name = "service_bookings",
        indexes = {
        @Index(name = "ix_service_bookings_product", columnList = "product_id, starts_at"),
        @Index(name = "ix_service_bookings_company", columnList = "company_id, starts_at"),
        @Index(name = "ix_service_bookings_order", columnList = "order_id"),
        @Index(name = "ix_service_bookings_purchase", columnList = "purchase_id"),
        @Index(name = "ix_service_bookings_status", columnList = "status, starts_at")},
        check = @CheckConstraint(name = "ck_service_bookings_status",
                constraint = "status IN ('PENDING_PAYMENT', 'CONFIRMED', 'ATTENDED', 'NO_SHOW', 'CANCELLED')"))
public class ServiceBookingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "company_id", columnDefinition = "bigint not null")
    private Long companyId;

    @Column(name = "product_id", columnDefinition = "bigint not null")
    private Long productId;

    @Column(name = "sku_id", columnDefinition = "bigint")
    private Long skuId;

    @Column(name = "order_id", columnDefinition = "bigint not null")
    private Long orderId;

    @Column(name = "purchase_id", columnDefinition = "bigint not null")
    private Long purchaseId;

    @Column(name = "store_id", columnDefinition = "bigint not null")
    private Long storeId;

    @Column(name = "starts_at", columnDefinition = "datetime(6) not null")
    private java.time.LocalDateTime startsAt;

    @Column(name = "ends_at", columnDefinition = "datetime(6) not null")
    private java.time.LocalDateTime endsAt;

    @Column(name = "status", columnDefinition = "varchar(16) not null")
    private String status;

    @Column(name = "customer_name", columnDefinition = "varchar(200)")
    private String customerName;

    @Column(name = "notes", columnDefinition = "varchar(500)")
    private String notes;

    @Column(name = "reminded_at", columnDefinition = "datetime(6)")
    private java.time.LocalDateTime remindedAt;

    @Column(name = "created_at", columnDefinition = "datetime(6) not null")
    private java.time.LocalDateTime createdAt;

    @Column(name = "updated_at", columnDefinition = "datetime(6) not null")
    private java.time.LocalDateTime updatedAt;

    @Column(name = "updated_by", columnDefinition = "varchar(120)")
    private String updatedBy;
}
