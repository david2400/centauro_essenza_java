package com.essenza.draco.modules.billing.application.input.tax_rate;

import com.essenza.draco.modules.billing.domain.dto.tax_rate.SaveTaxRateDto;
import com.essenza.draco.modules.billing.domain.dto.tax_rate.TaxRateDto;

public interface CreateTaxRateUseCase {
    TaxRateDto create(SaveTaxRateDto input);
}
