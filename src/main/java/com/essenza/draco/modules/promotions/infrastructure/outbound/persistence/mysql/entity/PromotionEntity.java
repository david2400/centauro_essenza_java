package com.essenza.draco.modules.promotions.infrastructure.outbound.persistence.mysql.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Promoción automática de la tienda (oferta con tiempo, lleva X paga Y, pack, descuento por cantidad). Sus productos,
 * categorías y unidades del pack están en {@link PromotionItemEntity}. Borrado lógico ({@code deleted}).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "promotions",
        indexes = {@Index(name = "ix_promotions_company_active", columnList = "company_id, active, starts_at")},
        check = {
                @CheckConstraint(name = "ck_promotions_type",
                        constraint = "promotion_type IN ('TIMED_PRICE', 'BUY_X_PAY_Y', 'PACK', 'QUANTITY_DISCOUNT')"),
                @CheckConstraint(name = "ck_promotions_discount_type",
                        constraint = "discount_type IS NULL OR discount_type IN ('PERCENT', 'AMOUNT')")})
public class PromotionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_promotion")
    private Long id;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(name = "name", nullable = false, length = 160)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "promotion_type", nullable = false, length = 20)
    private String type;

    @Column(name = "discount_type", length = 10)
    private String discountType;

    @Column(name = "discount_value", precision = 15, scale = 2)
    private BigDecimal discountValue;

    @Column(name = "buy_quantity")
    private Integer buyQuantity;

    @Column(name = "pay_quantity")
    private Integer payQuantity;

    @Column(name = "min_quantity")
    private Integer minQuantity;

    @Column(name = "pack_price", precision = 15, scale = 2)
    private BigDecimal packPrice;

    /** Se suma con un cupón; si no, el comprador recibe lo que más le convenga. */
    @Column(name = "combinable", nullable = false)
    private boolean combinable;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(name = "ends_at")
    private LocalDateTime endsAt;

    @Column(name = "deleted", nullable = false)
    private boolean deleted;

    @Column(name = "created_by", length = 120)
    private String createdBy;

    @Column(name = "updated_by", length = 120)
    private String updatedBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
