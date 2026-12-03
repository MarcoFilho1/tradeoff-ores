package io.github.marcofilho1.tradeoffores.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Texto das dicas, sem depender do Minecraft. Benefício ou custo vem da lista do perfil, não do sinal. */
public final class EffectText {
  public static final String ATTR_PREFIX = "tradeoff_ores.tooltip.attr.";
  public static final String DURABILITY = "tradeoff_ores.tooltip.durability";
  private static final String MINUS = "−";

  private EffectText() {}

  public static List<EffectLine> lines(
      OreType ore, BaseTier tier, Optional<ArmorPiece> piece, Optional<ToolKind> tool) {
    List<EffectLine> benefits = new ArrayList<>();
    List<EffectLine> costs = new ArrayList<>();
    Optional<OreProfile> profile = OreProfiles.of(ore);
    if (profile.isEmpty()) return List.of();
    OreProfile p = profile.get();
    if (piece.isPresent()) {
      double weight = piece.get().weight();
      for (AttrSpec s : p.armorBenefitCap()) {
        benefits.add(new EffectLine(ATTR_PREFIX + s.attributeId(), s.amount() * weight * tier.strength(), true));
      }
      for (AttrSpec s : p.armorCostCap()) {
        costs.add(new EffectLine(ATTR_PREFIX + s.attributeId(), s.amount() * weight, false));
      }
    }
    if (tool.isPresent()) {
      ToolKind kind = tool.get();
      for (AttrSpec s : p.toolBenefit().getOrDefault(kind, List.of())) {
        benefits.add(new EffectLine(ATTR_PREFIX + s.attributeId(), s.amount() * tier.strength(), true));
      }
      for (AttrSpec s : p.toolCost().getOrDefault(kind, List.of())) {
        costs.add(new EffectLine(ATTR_PREFIX + s.attributeId(), s.amount(), false));
      }
      Double durability = p.toolDurabilityMultiplier().get(kind);
      if (durability != null && durability != 1.0) {
        costs.add(new EffectLine(DURABILITY, durability, false));
      }
      behaviors(ore, kind, tier, benefits, costs);
    }
    List<EffectLine> all = new ArrayList<>(benefits);
    all.addAll(costs);
    return List.copyOf(all);
  }

  /** Comportamentos que não são atributos (Tarefa 8). Chaves por minério, só para a Celerita por enquanto. */
  private static void behaviors(
      OreType ore, ToolKind kind, BaseTier tier, List<EffectLine> benefits, List<EffectLine> costs) {
    if (ore != OreType.CELERITA) return;
    String prefix = "tradeoff_ores.tooltip." + ore.id() + ".";
    switch (kind) {
      case AXE -> {
        int logs = switch (tier) { case IRON -> 4; case DIAMOND -> 6; case NETHERITE -> 8; };
        benefits.add(new EffectLine(prefix + "axe_benefit", logs, true));
        costs.add(new EffectLine(prefix + "axe_cost", 0, false));
      }
      case SHOVEL -> benefits.add(new EffectLine(prefix + "shovel_benefit", 0, true));
      case HOE -> benefits.add(new EffectLine(
          prefix + (tier == BaseTier.IRON ? "hoe_line" : "hoe_area"), 0, true));
      default -> { }
    }
  }

  /** Todo minério com perfil tem um benefício de conjunto com chave tradeoff_ores.tooltip.set.<id>. */
  public static boolean hasSetPerk(OreType ore) {
    return OreProfiles.of(ore).isPresent();
  }

  /** Valor da linha como texto: porcentagem com sinal, dano em pontos com sinal, ou número simples. */
  public static String format(EffectLine line) {
    String key = line.translationKey();
    if (key.equals(ATTR_PREFIX + "attack_damage")) return signed(line.value(), "");
    if (key.startsWith(ATTR_PREFIX)) return signed(line.value() * 100, "%");
    return number(line.value());
  }

  /** Porcentagem sem sinal, por exemplo 0.8 vira "80%". */
  public static String percent(double fraction) {
    return number(fraction * 100) + "%";
  }

  private static String signed(double value, String suffix) {
    String body = number(Math.abs(value));
    if (value < 0 && !body.equals("0")) return MINUS + body + suffix;
    return "+" + body + suffix;
  }

  private static String number(double value) {
    double rounded = Math.round(value * 10) / 10.0;
    if (rounded == Math.rint(rounded)) return String.valueOf((long) rounded);
    return String.format(Locale.ROOT, "%.1f", rounded);
  }
}
