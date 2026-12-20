package com.essenza.draco.modules.billing.application.input.settings;

import com.essenza.draco.modules.billing.domain.dto.settings.BillingSettingsDto;

public interface GetBillingSettingsUseCase {
    BillingSettingsDto get();
}
