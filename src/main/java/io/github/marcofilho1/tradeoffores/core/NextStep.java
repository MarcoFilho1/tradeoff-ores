package io.github.marcofilho1.tradeoffores.core;

import java.util.Locale;

/** Etapa de um item intermediario do minerio. Cada etapa tem uma dica do proximo passo. */
public enum NextStep {
  RAW, FRAGMENT, INGOT;

  public String translationKey() {
    return "tradeoff_ores.tooltip.next_step." + name().toLowerCase(Locale.ROOT);
  }
}
