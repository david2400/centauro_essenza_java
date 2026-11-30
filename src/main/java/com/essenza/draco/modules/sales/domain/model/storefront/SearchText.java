package com.essenza.draco.modules.sales.domain.model.storefront;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Texto de la búsqueda del catálogo para el índice FULLTEXT (parser ngram) de {@code storefront_product_search}.
 *
 * <p>Cada palabra de 2 o más letras o dígitos se vuelve una frase obligatoria ({@code +"pala"}): con ngram eso
 * encuentra la palabra también dentro de otra ("cami" encuentra "camiseta"). Todo lo que no es letra o dígito separa
 * palabras, así que los operadores del modo booleano ({@code + - * " ( ) < > ~ @}) nunca llegan a MySQL.
 */
public final class SearchText {

    /** Palabras como máximo: una búsqueda más larga no mejora el resultado y encarece la consulta. */
    static final int MAX_TERMS = 8;
    /** Tamaño mínimo de palabra: el del token ngram (ngram_token_size=2). */
    static final int MIN_TERM = 2;

    private SearchText() {
    }

    /** Palabras útiles de la búsqueda, en minúsculas y sin repetir; vacío si no queda ninguna. */
    public static List<String> terms(String q) {
        if (q == null || q.isBlank()) {
            return List.of();
        }
        Set<String> terms = new LinkedHashSet<>();
        for (String word : q.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+")) {
            if (word.length() >= MIN_TERM) {
                terms.add(word.length() > 40 ? word.substring(0, 40) : word);
            }
            if (terms.size() == MAX_TERMS) {
                break;
            }
        }
        return List.copyOf(terms);
    }

    /** Texto para comparar sin tildes ni mayúsculas ("Café" y "cafe" son iguales). */
    public static String fold(String value) {
        if (value == null) {
            return "";
        }
        return java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT).strip();
    }

    /** Consulta en modo booleano ({@code +"a" +"b"}) o {@code null} si la búsqueda no tiene palabras útiles. */
    public static String booleanQuery(String q) {
        List<String> terms = terms(q);
        if (terms.isEmpty()) {
            return null;
        }
        List<String> parts = new ArrayList<>(terms.size());
        terms.forEach(t -> parts.add("+\"" + t + "\""));
        return String.join(" ", parts);
    }
}
