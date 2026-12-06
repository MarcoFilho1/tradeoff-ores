package io.github.marcofilho1.tradeoffores.core;

import java.util.List;
import java.util.Locale;

/** Etapa de um item intermediario do minerio. Cada etapa tem uma dica do proximo passo em duas linhas curtas. */
public enum NextStep {
  RAW, FRAGMENT, INGOT;

  /** Duas linhas: uma linha so passa da largura da janela com escala de interface maior. */
  public List<String> translationKeys() {
    String base = "tradeoff_ores.tooltip.next_step." + name().toLowerCase(Locale.ROOT) + ".";
    return List.of(base + 1, base + 2);
  }
}
