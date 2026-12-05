package io.github.marcofilho1.tradeoffores.core;

import java.util.List;
import java.util.Map;

/** A missing durability multiplier means 1.0. */
public record OreProfile(
    List<AttrSpec> armorBenefitCap,
    List<AttrSpec> armorCostCap,
    List<SpecialSpec> armorSpecialBenefitCap,
    List<SpecialSpec> armorSpecialCostCap,
    Map<ToolKind, List<AttrSpec>> toolBenefit,
    Map<ToolKind, List<AttrSpec>> toolCost,
    Map<ToolKind, Double> toolDurabilityMultiplier) {}
