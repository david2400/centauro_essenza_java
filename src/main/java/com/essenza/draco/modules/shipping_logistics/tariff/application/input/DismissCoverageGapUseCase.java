package com.essenza.draco.modules.shipping_logistics.tariff.application.input;

/** Descarta un destino sin cobertura de la lista. */
public interface DismissCoverageGapUseCase {

    void dismissGap(Long countryId, Long stateId, Long cityId);
}
