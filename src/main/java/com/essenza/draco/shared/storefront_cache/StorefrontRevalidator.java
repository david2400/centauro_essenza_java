package com.essenza.draco.shared.storefront_cache;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collection;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Avisa a la tienda pública que refresque su caché ({@code POST /api/revalidate} con {@code x-revalidate-secret}).
 *
 * <p>Junta las etiquetas y las envía en una sola llamada cada {@code debounce} (5 s): una importación de 500 productos
 * produce un aviso, no 500. Si la tienda no responde, guarda las etiquetas para el siguiente intento; tras
 * {@code MAX_ATTEMPTS} las descarta con un aviso en el log (la caché de la tienda vence sola en 30–60 s). Nunca hace
 * fallar la operación del panel: corre aparte, después de responder.</p>
 */
public class StorefrontRevalidator {

    private static final Logger log = LoggerFactory.getLogger(StorefrontRevalidator.class);
    static final int MAX_ATTEMPTS = 3;

    /** Etiqueta → intentos fallidos. */
    private final ConcurrentHashMap<String, Integer> pending = new ConcurrentHashMap<>();
    private final URI url;
    private final String secret;
    private final HttpClient http;
    private final Duration timeout;

    public StorefrontRevalidator(String url, String secret, Duration timeout) {
        this.url = URI.create(url);
        this.secret = secret;
        this.timeout = timeout;
        // HTTP/1.1: con http:// el cliente de Java intenta subir a HTTP/2 (h2c) y algunos servidores (Next) lo rechazan.
        this.http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).connectTimeout(timeout).build();
    }

    public void request(Collection<String> tags) {
        tags.forEach(tag -> pending.putIfAbsent(tag, 0));
    }

    /** Envía lo acumulado. Lo llama el programador cada {@code debounce}. */
    public void flush() {
        if (pending.isEmpty()) {
            return;
        }
        Set<String> tags = new TreeSet<>(pending.keySet());
        if (send(tags)) {
            tags.forEach(pending::remove);
            return;
        }
        for (String tag : tags) {
            Integer attempts = pending.computeIfPresent(tag, (k, n) -> n + 1);
            if (attempts != null && attempts >= MAX_ATTEMPTS) {
                pending.remove(tag);
                log.warn("Caché de la tienda: se descarta el aviso '{}' tras {} intentos (vence sola)", tag, attempts);
            }
        }
    }

    /** Para pruebas. */
    Set<String> pending() {
        return Set.copyOf(pending.keySet());
    }

    boolean send(Set<String> tags) {
        String body = tags.stream().map(t -> "\"" + t.replace("\\", "\\\\").replace("\"", "\\\"") + "\"")
                .collect(Collectors.joining(",", "{\"tags\":[", "]}"));
        HttpRequest request = HttpRequest.newBuilder(url).timeout(timeout)
                .header("Content-Type", "application/json")
                .header("x-revalidate-secret", secret)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        try {
            HttpResponse<Void> response = http.send(request, HttpResponse.BodyHandlers.discarding());
            if (response.statusCode() / 100 == 2) {
                log.debug("Caché de la tienda refrescada: {}", tags);
                return true;
            }
            log.warn("Caché de la tienda: {} respondió {} (revisa REVALIDATE_SECRET en ambos lados)", url, response.statusCode());
            return false;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception ex) {
            log.warn("Caché de la tienda: no se pudo avisar a {} ({})", url, ex.toString());
            return false;
        }
    }
}
