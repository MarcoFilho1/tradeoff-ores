package io.github.marcofilho1.tradeoffores.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class NextStepTest {
  @Test void cadaEtapaTemSuaChave() {
    assertEquals("tradeoff_ores.tooltip.next_step.raw", NextStep.RAW.translationKey());
    assertEquals("tradeoff_ores.tooltip.next_step.fragment", NextStep.FRAGMENT.translationKey());
    assertEquals("tradeoff_ores.tooltip.next_step.ingot", NextStep.INGOT.translationKey());
  }

  @Test void chavesSaoDiferentes() {
    Set<String> keys = new HashSet<>();
    for (NextStep step : NextStep.values()) {
      assertTrue(keys.add(step.translationKey()), step.name());
    }
  }
}
