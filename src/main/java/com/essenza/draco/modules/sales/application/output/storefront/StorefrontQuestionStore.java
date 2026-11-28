package com.essenza.draco.modules.sales.application.output.storefront;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Preguntas públicas sobre productos de la tienda (tabla {@code product_questions}). Fechas en UTC. */
public interface StorefrontQuestionStore {

    record QuestionRow(long id, long productId, String productName, String productSlug, String question, String answer,
                       String status, Instant createdAt, Instant answeredAt) {
    }

    record QuestionPage(List<QuestionRow> rows, long total) {
    }

    long insert(long companyId, long productId, String question, Instant at);

    /** Respondidas de un producto, la respuesta más reciente primero. */
    QuestionPage answered(long companyId, long productId, int offset, int limit);

    /** Bandeja del panel: las de un estado, las más antiguas primero (para responder en orden). */
    QuestionPage byStatus(long companyId, String status, int offset, int limit);

    Optional<QuestionRow> find(long companyId, long id);

    /** Cambia el estado y la respuesta solo si sigue en {@code expectedStatus}; devuelve si cambió. */
    boolean resolve(long companyId, long id, String expectedStatus, String status, String answer, String by, Instant at);
}
