package com.essenza.draco.modules.promotions.infrastructure.outbound.persistence.mysql.entity;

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
 * A qué aplica una promoción: un producto o una categoría. En un pack, cada fila es un producto con sus unidades
 * ({@code quantity}); en los demás tipos {@code quantity} es 1.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "promotion_items",
        indexes = {@Index(name = "ix_promotion_items_promotion", columnList = "promotion_id")},
        check = {
                @CheckConstraint(name = "ck_promotion_items_target", constraint = "product_id IS NOT NULL OR category_id IS NOT NULL"),
                @CheckConstraint(name = "ck_promotion_items_quantity", constraint = "quantity BETWEEN 1 AND 99")})
public class PromotionItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_promotion_item")
    private Long id;

    @Column(name = "promotion_id", nullable = false)
    private Long promotionId;

    @Column(name = "product_id")
    private Long productId;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "quantity", nullable = false)
    private int quantity = 1;

    public PromotionItemEntity(Long promotionId, Long productId, Long categoryId, int quantity) {
        this.promotionId = promotionId;
        this.productId = productId;
        this.categoryId = categoryId;
        this.quantity = quantity;
    }
}
