package com.essenza.draco.modules.sales.infrastructure.outbound.persistence.mysql.entity;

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
 * Tabla {@code order_messages}: conversación de un subpedido entre el comprador y la tienda. {@code author_name} solo
 * para la tienda (quién respondió en el panel); el comprador no se identifica más que por su enlace. La escribe y la
 * lee {@code StorefrontSupportJdbcStore}; esta clase solo declara el esquema.
 */
@Getter
@Entity
@Table(name = "order_messages",
        indexes = {
        @Index(name = "ix_order_messages_order", columnList = "order_id, id"),
        @Index(name = "ix_order_messages_company", columnList = "company_id, created_at")},
        check = {
        @CheckConstraint(name = "ck_order_messages_author", constraint = "author IN ('BUYER', 'STORE')")})
public class OrderMessageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "company_id", columnDefinition = "bigint not null")
    private Long companyId;

    @Column(name = "order_id", columnDefinition = "bigint not null")
    private Long orderId;

    @Column(name = "author", columnDefinition = "varchar(10) not null")
    private String author;

    @Column(name = "author_name", columnDefinition = "varchar(120)")
    private String authorName;

    @Column(name = "body", columnDefinition = "varchar(1000) not null")
    private String body;

    @Column(name = "created_at", columnDefinition = "datetime(6) not null")
    private java.time.LocalDateTime createdAt;
}
