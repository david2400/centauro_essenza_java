package com.essenza.draco.modules.catalog.application.input.combo;

import com.essenza.draco.modules.catalog.domain.dto.combo.UpdateComboDto;
import com.essenza.draco.modules.catalog.domain.dto.combo.ComboDto;

public interface UpdateComboUseCase {
    ComboDto update(Long id, UpdateComboDto input);
}
