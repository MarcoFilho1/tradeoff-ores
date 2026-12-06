package io.github.marcofilho1.tradeoffores.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

class NextStepTest {
  private static final String PREFIX = "tradeoff_ores.tooltip.next_step.";

  @Test void cadaEtapaTemDuasLinhas() {
    assertEquals(List.of(PREFIX + "raw.1", PREFIX + "raw.2"), NextStep.RAW.translationKeys());
    assertEquals(List.of(PREFIX + "fragment.1", PREFIX + "fragment.2"), NextStep.FRAGMENT.translationKeys());
    assertEquals(List.of(PREFIX + "ingot.1", PREFIX + "ingot.2"), NextStep.INGOT.translationKeys());
  }

  @Test void chavesSaoDiferentes() {
    Set<String> keys = new HashSet<>();
    for (NextStep step : NextStep.values()) {
      for (String key : step.translationKeys()) {
        assertTrue(keys.add(key), key);
      }
    }
  }
}
