package io.github.marcofilho1.tradeoffores.core;

import java.util.function.DoubleSupplier;

/** Multiplicador de gasto de durabilidade das ferramentas fundidas. Java puro. */
public final class DurabilityScaling {
  private DurabilityScaling() {}

  /**
   * Dano vezes o multiplicador. 0 (ou negativo) fica igual. A parte fracionaria vira +1 com essa
   * chance: 1 × 1,5 da 2 se {@code random} &lt; 0,5, senao 1.
   */
  public static int scale(int damage, double multiplier, DoubleSupplier random) {
    if (damage <= 0 || multiplier == 1.0) {
      return damage;
    }
    double total = damage * multiplier;
    int whole = (int) Math.floor(total);
    double fraction = total - whole;
    if (fraction > 0.0 && random.getAsDouble() < fraction) {
      whole++;
    }
    return whole;
  }

  /** Multiplicador do minerio para o tipo de ferramenta; 1,0 se nao houver. */
  public static double multiplier(OreType ore, ToolKind kind) {
    return OreProfiles.of(ore)
        .map(p -> p.toolDurabilityMultiplier().getOrDefault(kind, 1.0))
        .orElse(1.0);
  }
}
