package com.essenza.draco.shared.storefront_cache;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

class StorefrontRevalidatorTest {

    /** Simula la tienda: responde según {@code ok} y guarda lo que recibió. */
    static class Fake extends StorefrontRevalidator {
        boolean ok = true;
        final List<Set<String>> sent = new ArrayList<>();

        Fake() {
            super("http://localhost:1/api/revalidate", "x".repeat(32), Duration.ofSeconds(1));
        }

        @Override
        boolean send(Set<String> tags) {
            sent.add(Set.copyOf(tags));
            return ok;
        }
    }

    @Test
    void juntaLasEtiquetasEnUnSoloAviso() {
        Fake fake = new Fake();
        fake.request(Set.of("catalog"));
        fake.request(Set.of("catalog", "brands"));
        fake.request(Set.of("store"));
        fake.flush();
        assertThat(fake.sent).containsExactly(Set.of("catalog", "brands", "store"));
        fake.flush();
        assertThat(fake.sent).hasSize(1); // nada pendiente: no vuelve a llamar
    }

    @Test
    void reintentaYDescartaTrasVariosFallos() {
        Fake fake = new Fake();
        fake.ok = false;
        fake.request(Set.of("catalog"));
        for (int i = 0; i < StorefrontRevalidator.MAX_ATTEMPTS - 1; i++) {
            fake.flush();
            assertThat(fake.pending()).containsExactly("catalog");
        }
        fake.flush();
        assertThat(fake.pending()).isEmpty();
        assertThat(fake.sent).hasSize(StorefrontRevalidator.MAX_ATTEMPTS);
    }

    @Test
    void siLaTiendaVuelveSeEnviaLoPendiente() {
        Fake fake = new Fake();
        fake.ok = false;
        fake.request(Set.of("catalog"));
        fake.flush();
        fake.ok = true;
        fake.request(Set.of("store"));
        fake.flush();
        assertThat(fake.sent.get(1)).containsExactlyInAnyOrder("catalog", "store");
        assertThat(fake.pending()).isEmpty();
    }
}
