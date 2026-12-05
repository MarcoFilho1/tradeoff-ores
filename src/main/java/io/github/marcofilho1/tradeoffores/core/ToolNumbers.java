package io.github.marcofilho1.tradeoffores.core;

/** Numeros dos comportamentos das ferramentas que escalam pela base. Java puro. */
public final class ToolNumbers {
  private ToolNumbers() {}

  /** Machado da Brasita: o escudo do alvo fica desligado por 1 + forca da base vezes o tempo normal. */
  public static double shieldDisableMultiplier(BaseTier tier) {
    return 1.0 + tier.strength();
  }

  /** Picareta da Vitalita: vida curada ao quebrar um minerio (em pontos de vida; 1,0 = meio coracao). */
  public static double oreHeal(BaseTier tier) {
    return 1.0 * tier.strength();
  }

  /** Machado da Vitalita: chance de uma maca extra ao quebrar folha de carvalho (o jogo da 0,005). */
  public static double extraAppleChance(BaseTier tier) {
    return 0.01 * tier.strength();
  }

  /** Pa da Vitalita: chance de uma semente de trigo extra ao cavar grama. */
  public static double extraSeedChance(BaseTier tier) {
    return 0.10 * tier.strength();
  }

  /** Pa da Vitalita: chance de uma muda de carvalho extra ao cavar grama. */
  public static double extraSaplingChance(BaseTier tier) {
    return 0.03 * tier.strength();
  }

  /** Enxada da Vitalita: chance de cada plantacao proxima crescer um estagio ao arar. */
  public static double growChance(BaseTier tier) {
    return 0.5 * tier.strength();
  }
}
