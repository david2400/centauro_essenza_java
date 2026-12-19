package com.essenza.draco.modules.sales.application.input.storefront;

/** Deja una pregunta pendiente de respuesta (con límite por IP y sin datos de contacto). */
public interface AskStorefrontQuestionUseCase {

    void ask(String slugOrId, String text, String clientKey);
}
