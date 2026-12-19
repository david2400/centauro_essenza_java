package com.essenza.draco.modules.sales.application.input.dispatch;

import java.time.LocalDate;

/** Fecha compromiso de entrega de una orden según su recorrido y la transportadora. */
public interface GetDispatchPromiseUseCase {

    LocalDate promise(long orderId);
}
