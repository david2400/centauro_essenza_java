package com.essenza.draco.modules.catalog.application.services.product_combo;

import jakarta.validation.Valid;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.essenza.draco.modules.catalog.domain.dto.product_combo.ProductComboDto;
import com.essenza.draco.modules.catalog.domain.dto.product_combo.UpdateProductComboDto;
import com.essenza.draco.modules.catalog.application.input.product_combo.UpdateProductComboUseCase;
import com.essenza.draco.modules.catalog.application.output.repository.ProductComboRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class UpdateProductComboService implements UpdateProductComboUseCase {

    private final ProductComboRepository productComboRepository;

    @Override
    public ProductComboDto update(Long id, @Valid UpdateProductComboDto input) {
        return productComboRepository.update(id, input);
    }
}
