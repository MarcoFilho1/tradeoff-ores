package io.github.marcofilho1.tradeoffores.core;

/** Numeros dos comportamentos das ferramentas que escalam pela base. Java puro. */
public final class ToolNumbers {
  private ToolNumbers() {}

  /** Machado da Brasita: o escudo do alvo fica desligado por 1 + forca da base vezes o tempo normal. */
  public static double shieldDisableMultiplier(BaseTier tier) {
    return 1.0 + tier.strength();
  }
}
