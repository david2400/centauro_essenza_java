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
 * Tabla {@code product_questions}: preguntas públicas de los compradores sobre un producto de la tienda en línea y su
 * respuesta. Solo se publican las respondidas. No guarda quién preguntó (ni nombre ni contacto): solo el texto.
 * La escriben y la leen {@code StorefrontQuestionJdbcStore}; esta clase solo declara el esquema.
 */
@Getter
@Entity
@Table(name = "product_questions",
        indexes = {
        @Index(name = "ix_product_questions_product", columnList = "company_id, product_id, status, answered_at"),
        @Index(name = "ix_product_questions_status", columnList = "company_id, status, created_at")},
        check = {
        @CheckConstraint(name = "ck_product_questions_status", constraint = "status IN ('PENDING', 'ANSWERED', 'HIDDEN')")})
public class ProductQuestionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "company_id", columnDefinition = "bigint not null")
    private Long companyId;

    @Column(name = "product_id", columnDefinition = "bigint not null")
    private Long productId;

    @Column(name = "question", columnDefinition = "varchar(500) not null")
    private String question;

    @Column(name = "answer", columnDefinition = "varchar(1000)")
    private String answer;

    @Column(name = "status", columnDefinition = "varchar(10) not null")
    private String status;

    @Column(name = "created_at", columnDefinition = "datetime(6) not null")
    private java.time.LocalDateTime createdAt;

    @Column(name = "answered_at", columnDefinition = "datetime(6)")
    private java.time.LocalDateTime answeredAt;

    /** Usuario del panel que respondió u ocultó la pregunta. */
    @Column(name = "answered_by", columnDefinition = "varchar(50)")
    private String answeredBy;
}
