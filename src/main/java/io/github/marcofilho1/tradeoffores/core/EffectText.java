package io.github.marcofilho1.tradeoffores.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Texto das dicas, sem depender do Minecraft. Benefício ou custo vem da lista do perfil, não do sinal. */
public final class EffectText {
  public static final String ATTR_PREFIX = "tradeoff_ores.tooltip.attr.";
  public static final String SPECIAL_PREFIX = "tradeoff_ores.tooltip.special.";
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
        benefits.add(attr(s, s.amount() * weight * tier.strength(), true));
      }
      for (SpecialSpec s : p.armorSpecialBenefitCap()) {
        benefits.add(new EffectLine(SPECIAL_PREFIX + s.key(), s.cap() * weight * tier.strength(), true));
      }
      for (AttrSpec s : p.armorCostCap()) {
        costs.add(attr(s, s.amount() * weight, false));
      }
      for (SpecialSpec s : p.armorSpecialCostCap()) {
        costs.add(new EffectLine(SPECIAL_PREFIX + s.key(), s.cap() * weight, false));
      }
    }
    if (tool.isPresent()) {
      ToolKind kind = tool.get();
      for (AttrSpec s : p.toolBenefit().getOrDefault(kind, List.of())) {
        benefits.add(attr(s, s.amount() * tier.strength(), true));
      }
      for (AttrSpec s : p.toolCost().getOrDefault(kind, List.of())) {
        costs.add(attr(s, s.amount(), false));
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

  private static EffectLine attr(AttrSpec spec, double value, boolean benefit) {
    return new EffectLine(ATTR_PREFIX + spec.attributeId(), value, benefit, spec.op());
  }

  /** Comportamentos que não são atributos. Chaves tradeoff_ores.tooltip.<minério>.<ferramenta>_<efeito>. */
  private static void behaviors(
      OreType ore, ToolKind kind, BaseTier tier, List<EffectLine> benefits, List<EffectLine> costs) {
    String prefix = "tradeoff_ores.tooltip." + ore.id() + "." + kind.name().toLowerCase(Locale.ROOT) + "_";
    boolean line = tier == BaseTier.IRON;
    switch (ore) {
      case CELERITA -> {
        switch (kind) {
          case AXE -> {
            int logs = switch (tier) { case IRON -> 4; case DIAMOND -> 6; case NETHERITE -> 8; };
            benefits.add(new EffectLine(prefix + "benefit", logs, true));
            costs.add(plain(prefix + "cost", false));
          }
          case SHOVEL -> benefits.add(plain(prefix + "benefit", true));
          case HOE -> benefits.add(plain(prefix + (line ? "line" : "area"), true));
          default -> { }
        }
      }
      case BRASITA -> {
        switch (kind) {
          case PICKAXE -> benefits.add(plain(prefix + (line ? "line" : "area"), true));
          case AXE -> benefits.add(new EffectLine(
              prefix + "shield_disable", ToolNumbers.shieldDisableMultiplier(tier), true));
          case HOE -> {
            benefits.add(plain(prefix + (line ? "line" : "area"), true));
            costs.add(plain(prefix + "cost", false));
          }
          default -> { }
        }
      }
      case VITALITA -> {
        switch (kind) {
          case PICKAXE -> benefits.add(new EffectLine(prefix + "heal", ToolNumbers.oreHeal(tier) / 2, true));
          case AXE -> benefits.add(new EffectLine(prefix + "apple", ToolNumbers.extraAppleChance(tier), true));
          case SHOVEL -> {
            benefits.add(new EffectLine(prefix + "seed", ToolNumbers.extraSeedChance(tier), true));
            benefits.add(new EffectLine(prefix + "sapling", ToolNumbers.extraSaplingChance(tier), true));
          }
          case HOE -> {
            benefits.add(new EffectLine(prefix + "grow", ToolNumbers.growChance(tier), true));
            costs.add(plain(prefix + "cost", false));
          }
          case SWORD -> benefits.add(new EffectLine(prefix + "lifesteal", 0.15 * tier.strength(), true));
        }
      }
      case PLUMINITA -> {
        switch (kind) {
          case PICKAXE, AXE -> benefits.add(new EffectLine(prefix + "air", ToolNumbers.airMiningDivisor(tier), true));
          case SHOVEL -> {
            benefits.add(new EffectLine(prefix + "launch", ToolNumbers.launchCooldownTicks(tier) / 20.0, true));
            costs.add(plain(prefix + "cost", false));
          }
          case SWORD -> {
            benefits.add(new EffectLine(prefix + "air",
                DamageRules.multiplier(ore, kind, tier, new AttackContext(true, false)), true));
            costs.add(new EffectLine(prefix + "ground",
                DamageRules.multiplier(ore, kind, tier, new AttackContext(false, false)), false));
          }
          default -> { }
        }
      }
      case UMBRITA -> {
        switch (kind) {
          case PICKAXE, SHOVEL -> benefits.add(new EffectLine(prefix + "silent", ToolNumbers.silentChance(tier), true));
          case AXE -> benefits.add(new EffectLine(prefix + "blind", ToolNumbers.blindTicks(tier) / 20.0, true));
          case HOE -> benefits.add(new EffectLine(prefix + "dark", ToolNumbers.darkGrowthRadius(tier), true));
          case SWORD -> {
            benefits.add(new EffectLine(prefix + "back",
                DamageRules.multiplier(ore, kind, tier, new AttackContext(false, true)), true));
            costs.add(new EffectLine(prefix + "front",
                DamageRules.multiplier(ore, kind, tier, new AttackContext(false, false)), false));
          }
        }
      }
      default -> { }
    }
  }

  private static EffectLine plain(String key, boolean benefit) {
    return new EffectLine(key, Double.NaN, benefit);
  }

  /** Todo minério com perfil tem um benefício de conjunto com chave tradeoff_ores.tooltip.set.<id>. */
  public static boolean hasSetPerk(OreType ore) {
    return OreProfiles.of(ore).isPresent();
  }

  /**
   * Valor da linha como texto. Atributo: multiplicador vira porcentagem com sinal; soma vira número com
   * sinal (vida máxima em corações). Especial: porcentagem. Linha sem número: texto vazio.
   */
  public static String format(EffectLine line) {
    String key = line.translationKey();
    double value = line.value();
    if (Double.isNaN(value)) return "";
    if (line.op() != null) {
      if (line.op() == AttrOp.ADD_VALUE) {
        return signed(key.equals(ATTR_PREFIX + "max_health") ? value / 2 : value, "", 2);
      }
      return signed(value * 100, "%", 1);
    }
    if (key.startsWith(SPECIAL_PREFIX)) {
      return key.equals(SPECIAL_PREFIX + "exhaustion") ? signed(value * 100, "%", 1) : percent(value);
    }
    if (key.matches(".*_(apple|seed|sapling|silent|lifesteal|grow)")) return percent(value);
    return number(value, key.matches(".*_(heal|front|back|air|ground)") ? 2 : 1);
  }

  /** Há argumento de texto para esta linha? Falso quando o valor é NaN. */
  public static boolean hasValue(EffectLine line) {
    return !Double.isNaN(line.value());
  }

  /** Porcentagem sem sinal, por exemplo 0.8 vira "80%". */
  public static String percent(double fraction) {
    return number(fraction * 100) + "%";
  }

  private static String signed(double value, String suffix, int decimals) {
    String body = number(Math.abs(value), decimals);
    if (value < 0 && !body.equals("0")) return MINUS + body + suffix;
    return "+" + body + suffix;
  }

  private static String number(double value) {
    return number(value, 1);
  }

  /** Arredonda para no máximo {@code decimals} casas e tira zeros à direita. Ponto como separador. */
  private static String number(double value, int decimals) {
    double scale = Math.pow(10, decimals);
    double rounded = Math.round(value * scale) / scale;
    if (rounded == Math.rint(rounded)) return String.valueOf((long) rounded);
    String text = String.format(Locale.ROOT, "%." + decimals + "f", rounded);
    return text.replaceAll("0+$", "");
  }
}
