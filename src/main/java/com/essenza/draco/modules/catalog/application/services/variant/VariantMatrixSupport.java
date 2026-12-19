package com.essenza.draco.modules.catalog.application.services.variant;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.catalog.application.output.repository.AttributeRepository;
import com.essenza.draco.modules.catalog.application.output.repository.ProductAttributesStore;
import com.essenza.draco.modules.catalog.application.output.repository.ProductTemplateRepository;
import com.essenza.draco.modules.catalog.application.output.repository.VariantMatrixStore;
import com.essenza.draco.modules.catalog.application.output.repository.VariantMatrixStore.ChildData;
import com.essenza.draco.modules.catalog.application.output.repository.VariantMatrixStore.ProductInfo;
import com.essenza.draco.modules.catalog.domain.model.attribute.ProductTemplate;
import com.essenza.draco.modules.catalog.domain.model.attribute.TemplateAttribute;
import com.essenza.draco.modules.catalog.domain.model.variant.VariantPlanner;
import com.essenza.draco.shared.exceptions.NotFoundException;

/**
 * Apoyo compartido de la matriz de variantes: datos del producto y su plantilla, armado de las filas hijas
 * y códigos únicos de SKU.
 */
@Service
public class VariantMatrixSupport {

    final VariantMatrixStore store;
    final ProductAttributesStore attributesStore;
    final AttributeRepository attributes;
    final ProductTemplateRepository templates;

    public VariantMatrixSupport(VariantMatrixStore store, ProductAttributesStore attributesStore, AttributeRepository attributes,
                                ProductTemplateRepository templates) {
        this.store = store;
        this.attributesStore = attributesStore;
        this.attributes = attributes;
        this.templates = templates;
    }

    ProductInfo product(Long productId) {
        return store.product(productId).orElseThrow(() -> new NotFoundException("Producto no encontrado: " + productId));
    }

    ProductTemplate template(ProductInfo product) {
        return product.templateId() == null ? null : templates.findById(product.templateId()).orElse(null);
    }

    static Map<Long, TemplateAttribute> templateAxes(ProductTemplate template) {
        Map<Long, TemplateAttribute> out = new LinkedHashMap<>();
        if (template != null) {
            template.axes().forEach(axis -> out.put(axis.attributeId(), axis));
        }
        return out;
    }

    static ChildData childData(VariantPlanner.Row row, String name, Long imageAxisId, Map<Long, String> optionImages) {
        String image = row.imageUrl();
        if (image == null && imageAxisId != null) {
            image = optionImages.get(row.options().get(imageAxisId));
        }
        return new ChildData(name, row.price(), row.cost(), image, row.active());
    }

    String uniqueCode(String suggested, Long skuId) {
        String candidate = suggested;
        int suffix = 2;
        while (store.codeTaken(candidate, skuId)) {
            String tail = "-" + suffix++;
            candidate = (suggested.length() + tail.length() > 64 ? suggested.substring(0, 64 - tail.length()) : suggested) + tail;
        }
        return candidate;
    }

    static String baseCode(Long productId) {
        return String.format("SKU-%06d", productId);
    }

    static String blank(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
