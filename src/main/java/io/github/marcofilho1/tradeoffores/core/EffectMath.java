package io.github.marcofilho1.tradeoffores.core;

import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class EffectMath {
  private EffectMath() {}

  public static Map<AttrKey, Double> armorModifiers(List<WornPiece> worn) {
    Map<AttrKey, Double> out = new LinkedHashMap<>();
    for (WornPiece w : worn) {
      Optional<OreProfile> profile = OreProfiles.of(w.ore());
      if (profile.isEmpty()) continue;
      double weight = w.piece().weight();
      for (AttrSpec s : profile.get().armorBenefitCap()) {
        add(out, s, s.amount() * weight * w.tier().strength());
      }
      for (AttrSpec s : profile.get().armorCostCap()) {
        add(out, s, s.amount() * weight);
      }
    }
    return Collections.unmodifiableMap(out);
  }

  public static Map<String, Double> armorSpecials(List<WornPiece> worn) {
    Map<String, Double> out = new LinkedHashMap<>();
    for (WornPiece w : worn) {
      Optional<OreProfile> profile = OreProfiles.of(w.ore());
      if (profile.isEmpty()) continue;
      double weight = w.piece().weight();
      for (SpecialSpec s : profile.get().armorSpecialBenefitCap()) {
        out.merge(s.key(), s.cap() * weight * w.tier().strength(), Double::sum);
      }
      for (SpecialSpec s : profile.get().armorSpecialCostCap()) {
        out.merge(s.key(), s.cap() * weight, Double::sum);
      }
    }
    return Collections.unmodifiableMap(out);
  }

  public static Map<AttrKey, Double> toolModifiers(ToolKind kind, OreType ore, BaseTier tier) {
    Map<AttrKey, Double> out = new LinkedHashMap<>();
    Optional<OreProfile> profile = OreProfiles.of(ore);
    if (profile.isPresent()) {
      for (AttrSpec s : profile.get().toolBenefit().getOrDefault(kind, List.of())) {
        add(out, s, s.amount() * tier.strength());
      }
      for (AttrSpec s : profile.get().toolCost().getOrDefault(kind, List.of())) {
        add(out, s, s.amount());
      }
    }
    return Collections.unmodifiableMap(out);
  }

  public static Optional<OreType> fullSet(List<WornPiece> worn) {
    if (worn.isEmpty()) return Optional.empty();
    OreType ore = worn.get(0).ore();
    Set<ArmorPiece> slots = EnumSet.noneOf(ArmorPiece.class);
    for (WornPiece w : worn) {
      if (w.ore() != ore) return Optional.empty();
      slots.add(w.piece());
    }
    return slots.size() == ArmorPiece.values().length ? Optional.of(ore) : Optional.empty();
  }

  private static void add(Map<AttrKey, Double> out, AttrSpec spec, double value) {
    out.merge(new AttrKey(spec.attributeId(), spec.op()), value, Double::sum);
  }
}
