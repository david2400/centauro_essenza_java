package com.essenza.draco.modules.catalog.application.services.variant;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.dto.variant.VariantMatrixDto;
import com.essenza.draco.modules.catalog.application.input.variant.GetVariantMatrixUseCase;
import com.essenza.draco.modules.catalog.application.output.repository.VariantMatrixStore.AxisRecord;
import com.essenza.draco.modules.catalog.application.output.repository.VariantMatrixStore.ProductInfo;
import com.essenza.draco.modules.catalog.application.output.repository.VariantMatrixStore.VariantRecord;
import com.essenza.draco.modules.catalog.domain.model.attribute.Attribute;
import com.essenza.draco.modules.catalog.domain.model.attribute.AttributeOption;
import com.essenza.draco.modules.catalog.domain.model.attribute.ProductTemplate;
import com.essenza.draco.modules.catalog.domain.model.attribute.TemplateAttribute;

/** Lectura de la matriz de variantes: ejes (plantilla + propios), valores, combinaciones y uso de cada opción. */
@Service
public class GetVariantMatrixService implements GetVariantMatrixUseCase {

    private final VariantMatrixSupport support;

    public GetVariantMatrixService(VariantMatrixSupport support) {
        this.support = support;
    }

    @Override
    @Transactional(readOnly = true)
    public VariantMatrixDto get(Long productId) {
        ProductInfo product = support.product(productId);
        ProductTemplate template = support.template(product);
        Map<Long, TemplateAttribute> templateAxes = VariantMatrixSupport.templateAxes(template);
        List<AxisRecord> axes = support.store.axes(productId);
        if (axes.isEmpty()) {
            axes = templateAxes.values().stream()
                    .sorted(Comparator.comparingInt(TemplateAttribute::position))
                    .map(axis -> new AxisRecord(axis.attributeId(), axis.position(), false))
                    .toList();
        }
        Map<Long, Attribute> optionAttributes = support.attributes.findAll().stream()
                .filter(Attribute::isOption)
                .collect(Collectors.toMap(Attribute::getId, Function.identity(), (a, b) -> a, LinkedHashMap::new));
        List<VariantRecord> variants = support.store.variants(productId);
        List<Long> skuIds = variants.stream().map(VariantRecord::skuId).filter(Objects::nonNull).toList();
        Map<Long, Map<Long, Long>> skuOptions = support.attributesStore.skuOptions(skuIds);
        Set<Long> history = support.store.withHistory(skuIds);
        Map<Long, String> images = support.store.optionImages(productId);

        List<AxisRecord> sortedAxes = axes.stream().filter(axis -> optionAttributes.containsKey(axis.attributeId()))
                .sorted(Comparator.comparingInt(AxisRecord::position)).toList();
        Set<Long> axisIds = sortedAxes.stream().map(AxisRecord::attributeId).collect(Collectors.toSet());
        Map<Long, Long> usage = new HashMap<>();
        skuOptions.values().forEach(options -> options.forEach((attributeId, optionId) -> usage.merge(optionId, 1L, Long::sum)));

        List<VariantMatrixDto.Axis> axisDtos = new ArrayList<>();
        for (AxisRecord axis : sortedAxes) {
            Attribute definition = optionAttributes.get(axis.attributeId());
            List<VariantMatrixDto.Option> options = definition.getOptions().stream()
                    .sorted(Comparator.comparingInt(AttributeOption::position))
                    .map(option -> new VariantMatrixDto.Option(option.id(), option.value(), option.position(),
                            usage.containsKey(option.id()), usage.getOrDefault(option.id(), 0L), images.get(option.id())))
                    .toList();
            axisDtos.add(new VariantMatrixDto.Axis(definition.getId(), definition.getCode(), definition.getName(),
                    templateAxes.containsKey(definition.getId()), axis.imageAxis(), axis.position(), options));
        }
        List<VariantMatrixDto.AttributeRef> available = optionAttributes.values().stream()
                .filter(attribute -> !axisIds.contains(attribute.getId()))
                .map(attribute -> new VariantMatrixDto.AttributeRef(attribute.getId(), attribute.getCode(), attribute.getName(),
                        attribute.getOptions().size(), templateAxes.containsKey(attribute.getId())))
                .toList();
        List<VariantMatrixDto.Variant> variantDtos = variants.stream().map(v -> {
            Map<Long, Long> options = v.skuId() == null ? Map.of() : skuOptions.getOrDefault(v.skuId(), Map.of());
            List<VariantMatrixDto.OptionRef> refs = options.entrySet().stream()
                    .filter(entry -> axisIds.contains(entry.getKey()))
                    .map(entry -> new VariantMatrixDto.OptionRef(entry.getKey(), entry.getValue()))
                    .toList();
            boolean incomplete = axisIds.isEmpty() || !options.keySet().containsAll(axisIds);
            return new VariantMatrixDto.Variant(v.childId(), v.skuId(), v.skuCode(), v.name(), refs, v.price(), v.cost(),
                    v.compareAt(), v.barcode(), v.imageUrl(), v.active(), v.stock(),
                    v.skuId() != null && history.contains(v.skuId()), incomplete);
        }).toList();
        return new VariantMatrixDto(product.id(), product.name(), product.price(), product.cost(),
                VariantMatrixSupport.baseCode(productId),
                template == null ? null : template.getId(), template == null ? null : template.getName(), axisDtos,
                available, variantDtos);
    }
}
