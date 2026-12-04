package io.github.marcofilho1.tradeoffores.core;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class OreProfilesTest {
  @Test void todosOsMineriosTemPerfil() {
    for (OreType o : OreType.values()) {
      assertTrue(OreProfiles.of(o).isPresent(), o.name());
    }
  }
}
