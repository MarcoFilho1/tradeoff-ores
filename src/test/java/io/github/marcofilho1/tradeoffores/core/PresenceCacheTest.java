package io.github.marcofilho1.tradeoffores.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PresenceCacheTest {
  @Test void guardaAResposta() {
    Set<String> existing = new HashSet<>();
    PresenceCache<String> cache = new PresenceCache<>(existing::contains);
    assertFalse(cache.isPresent("a"));
    existing.add("a");
    assertFalse(cache.isPresent("a"), "a resposta antiga continua guardada");
  }

  @Test void limparFazConsultarDeNovo() {
    Set<String> existing = new HashSet<>();
    PresenceCache<String> cache = new PresenceCache<>(existing::contains);
    assertFalse(cache.isPresent("a"));
    existing.add("a");
    cache.clear();
    assertTrue(cache.isPresent("a"));
  }
}
