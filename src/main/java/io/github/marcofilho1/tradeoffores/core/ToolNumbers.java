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

  /**
   * Picareta e machado da Pluminita: o jogo divide a velocidade de cavar por 5 fora do chao; com a
   * ferramenta divide por 5^(1 − forca) (ferro ≈ 2,24; netherite 1, sem lentidao).
   */
  public static double airMiningDivisor(BaseTier tier) {
    return Math.pow(5.0, 1.0 - tier.strength());
  }

  /** Pa da Pluminita: recarga do lancamento em ticks, 60 / forca (ferro 120, diamante 75, netherite 60). */
  public static int launchCooldownTicks(BaseTier tier) {
    return (int) Math.round(60.0 / tier.strength());
  }

  /** Picareta e pa da Umbrita: chance de quebrar um bloco sem o evento de vibracao (igual a forca). */
  public static double silentChance(BaseTier tier) {
    return tier.strength();
  }

  /** Machado da Umbrita: Cegueira no alvo por 40 × forca ticks (ferro 20, diamante 32, netherite 40). */
  public static int blindTicks(BaseTier tier) {
    return (int) Math.round(40.0 * tier.strength());
  }

  /** Enxada da Umbrita: raio em blocos do crescimento no escuro, 4 × forca (ferro 2, diamante 3, netherite 4). */
  public static int darkGrowthRadius(BaseTier tier) {
    return (int) Math.round(4.0 * tier.strength());
  }
}
