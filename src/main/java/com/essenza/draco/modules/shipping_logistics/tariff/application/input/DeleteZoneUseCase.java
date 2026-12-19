package com.essenza.draco.modules.shipping_logistics.tariff.application.input;

/** Elimina una zona sin tarifas asociadas. */
public interface DeleteZoneUseCase {

    void deleteZone(long id);
}
