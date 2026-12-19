package com.essenza.draco.modules.catalog.application.services.variant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.catalog.application.dto.variant.CreateAxisOptionDto;
import com.essenza.draco.modules.catalog.application.dto.variant.VariantMatrixDto;
import com.essenza.draco.modules.catalog.application.input.variant.CreateVariantAxisOptionUseCase;
import com.essenza.draco.modules.catalog.domain.model.attribute.Attribute;
import com.essenza.draco.modules.catalog.domain.model.attribute.AttributeOption;
import com.essenza.draco.modules.catalog.domain.model.variant.VariantRuleViolation;
import com.essenza.draco.shared.exceptions.NotFoundException;

/** Crea un valor nuevo en un atributo de tipo opción desde la matriz de variantes. */
@Service
public class CreateVariantAxisOptionService implements CreateVariantAxisOptionUseCase {

    private final VariantMatrixSupport support;

    public CreateVariantAxisOptionService(VariantMatrixSupport support) {
        this.support = support;
    }

    @Override
    @Transactional
    public VariantMatrixDto.Option createOption(Long productId, CreateAxisOptionDto input) {
        support.product(productId);
        Attribute attribute = support.attributes.findById(input.attributeId())
                .orElseThrow(() -> new NotFoundException("El atributo " + input.attributeId() + " no existe."));
        if (!attribute.isOption()) {
            throw new VariantRuleViolation("\"" + attribute.getName() + "\" no es de tipo opción.");
        }
        String value = input.value().trim();
        if (value.length() > 120) {
            throw new VariantRuleViolation("El valor tiene máximo 120 caracteres.");
        }
        Long optionId = support.store.ensureOption(attribute.getId(), value);
        AttributeOption option = support.attributes.findById(attribute.getId()).flatMap(a -> a.option(optionId))
                .orElseThrow(() -> new NotFoundException("No se pudo crear el valor " + value + "."));
        return new VariantMatrixDto.Option(option.id(), option.value(), option.position(), false, 0, null);
    }
}
