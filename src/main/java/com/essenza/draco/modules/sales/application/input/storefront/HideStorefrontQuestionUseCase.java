package com.essenza.draco.modules.sales.application.input.storefront;

/** Oculta una pregunta (spam, ofensiva o que no es sobre el producto): deja de publicarse. */
public interface HideStorefrontQuestionUseCase {

    void hide(long id);
}
