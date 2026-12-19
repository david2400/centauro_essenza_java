package com.essenza.draco.modules.shipping_logistics.tariff.application.input;

/** Elimina un tarifario e invalida la caché de cotización. */
public interface DeleteRateCardUseCase {

    void deleteCard(long id);
}
