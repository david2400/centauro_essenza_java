package com.essenza.draco.modules.catalog.infrastructure.outbound.persistence.mysql.entity;

import com.essenza.draco.shared.common.domain.entity.AuditInfo;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "product_childs")
public class ProductChildEntity extends AuditInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_product_child")
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    private ProductEntity parent;

    @Column(nullable = false)
    private String name;

    @Column(length = 255)
    private String description;

    @Column(nullable = false)
    private Integer stock = 0;

    @Column(name = "unit_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "net_content", precision = 18, scale = 4)
    private BigDecimal netContent;

    @Column(name = "net_content_unit_id")
    private Long netContentUnitId;

    @Column(nullable = false)
    private Boolean available = true;

    /** V15: costo propio de la variante; nulo = costo del producto. */
    @Column(name = "cost_price", precision = 15, scale = 2)
    private BigDecimal costPrice;


}

