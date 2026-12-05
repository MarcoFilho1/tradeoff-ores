package io.github.marcofilho1.tradeoffores.core;

/** Multiplicadores de dano do golpe corpo a corpo com ferramenta fundida. Java puro. */
public final class DamageRules {
  /** Espada da Pluminita no chao: −15%. O custo nao escala pela base. */
  static final double PLUMINITA_GROUND = 0.85;
  /** Espada da Umbrita de frente (fora das costas do alvo): −25%. O custo nao escala pela base. */
  static final double UMBRITA_FRONT = 0.75;

  private DamageRules() {}

  /** Multiplicador do dano; 1,0 quando nao ha regra para esse minerio e ferramenta. */
  public static double multiplier(OreType ore, ToolKind kind, BaseTier tier, AttackContext context) {
    if (kind != ToolKind.SWORD) {
      return 1.0;
    }
    return switch (ore) {
      case PLUMINITA -> context.airborne() ? 1.0 + 0.5 * tier.strength() : PLUMINITA_GROUND;
      case UMBRITA -> context.fromBehind() ? 1.0 + tier.strength() : UMBRITA_FRONT;
      default -> 1.0;
    };
  }
}
