package io.github.marcofilho1.tradeoffores.core;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class OreProfiles {
  private static final AttrOp ADD = AttrOp.ADD_VALUE;
  private static final AttrOp BASE = AttrOp.ADD_MULTIPLIED_BASE;
  private static final AttrOp TOTAL = AttrOp.ADD_MULTIPLIED_TOTAL;
  private static final List<SpecialSpec> NO_SPECIAL = List.of();

  private static final OreProfile CELERITA = new OreProfile(
      List.of(new AttrSpec("block_break_speed", 0.80, BASE)),
      List.of(new AttrSpec("movement_speed", -0.20, TOTAL)),
      NO_SPECIAL,
      NO_SPECIAL,
      Map.of(
          ToolKind.PICKAXE, List.of(new AttrSpec("block_break_speed", 0.40, BASE)),
          ToolKind.SWORD, List.of(new AttrSpec("attack_speed", 0.20, TOTAL))),
      Map.of(
          ToolKind.SHOVEL, List.of(new AttrSpec("block_break_speed", -0.20, BASE)),
          ToolKind.SWORD, List.of(new AttrSpec("attack_damage", -1.0, ADD))),
      Map.of(ToolKind.PICKAXE, 2.0, ToolKind.HOE, 3.0));

  private static final OreProfile BRASITA = new OreProfile(
      List.of(new AttrSpec("attack_damage", 5.0, ADD)),
      List.of(new AttrSpec("attack_speed", -0.25, TOTAL)),
      NO_SPECIAL,
      NO_SPECIAL,
      Map.of(
          ToolKind.SHOVEL, List.of(new AttrSpec("attack_knockback", 1.0, ADD)),
          ToolKind.SWORD, List.of(new AttrSpec("attack_damage", 3.0, ADD))),
      Map.of(
          ToolKind.PICKAXE, List.of(new AttrSpec("block_break_speed", -0.40, BASE)),
          ToolKind.AXE, List.of(new AttrSpec("attack_speed", -0.15, TOTAL)),
          ToolKind.SHOVEL, List.of(new AttrSpec("block_break_speed", -0.20, BASE)),
          ToolKind.SWORD, List.of(new AttrSpec("attack_speed", -0.20, TOTAL))),
      Map.of());

  private static final OreProfile VITALITA = new OreProfile(
      List.of(new AttrSpec("max_health", 8.0, ADD)),
      List.of(),
      NO_SPECIAL,
      List.of(new SpecialSpec(SpecialSpec.EXHAUSTION, 0.5)),
      Map.of(),
      Map.of(
          ToolKind.PICKAXE, List.of(new AttrSpec("block_break_speed", -0.15, BASE)),
          ToolKind.AXE, List.of(new AttrSpec("block_break_speed", -0.10, BASE)),
          ToolKind.SHOVEL, List.of(new AttrSpec("block_break_speed", -0.10, BASE)),
          ToolKind.SWORD, List.of(new AttrSpec("attack_damage", -0.15, TOTAL))),
      Map.of());

  private static final OreProfile PLUMINITA = new OreProfile(
      List.of(new AttrSpec("jump_strength", 0.2, ADD), new AttrSpec("safe_fall_distance", 4.0, ADD)),
      List.of(new AttrSpec("armor", -0.25, TOTAL)),
      NO_SPECIAL,
      NO_SPECIAL,
      Map.of(ToolKind.HOE, List.of(new AttrSpec("block_interaction_range", 1.0, ADD))),
      Map.of(ToolKind.AXE, List.of(new AttrSpec("attack_damage", -0.10, TOTAL))),
      Map.of(ToolKind.PICKAXE, 1.5, ToolKind.HOE, 2.0));

  private static final OreProfile ZEFIRITA = new OreProfile(
      List.of(new AttrSpec("movement_speed", 0.30, TOTAL)),
      List.of(new AttrSpec("max_health", -4.0, ADD)),
      NO_SPECIAL,
      NO_SPECIAL,
      Map.of(
          ToolKind.PICKAXE, List.of(new AttrSpec("block_interaction_range", 1.0, ADD)),
          ToolKind.AXE, List.of(new AttrSpec("attack_knockback", 1.0, ADD)),
          ToolKind.SHOVEL, List.of(new AttrSpec("movement_speed", 0.15, TOTAL)),
          ToolKind.HOE, List.of(new AttrSpec("block_interaction_range", 2.0, ADD)),
          ToolKind.SWORD, List.of(new AttrSpec("entity_interaction_range", 1.0, ADD))),
      Map.of(
          ToolKind.PICKAXE, List.of(new AttrSpec("block_break_speed", -0.15, BASE)),
          ToolKind.AXE, List.of(new AttrSpec("attack_damage", -0.10, TOTAL)),
          ToolKind.SHOVEL, List.of(new AttrSpec("block_break_speed", -0.15, BASE)),
          ToolKind.SWORD, List.of(new AttrSpec("attack_damage", -2.0, ADD))),
      Map.of(ToolKind.HOE, 2.0));

  private static final OreProfile UMBRITA = new OreProfile(
      List.of(),
      List.of(new AttrSpec("attack_damage", -0.20, TOTAL)),
      List.of(new SpecialSpec(SpecialSpec.DETECTION, 0.5)),
      NO_SPECIAL,
      Map.of(),
      Map.of(
          ToolKind.PICKAXE, List.of(new AttrSpec("block_break_speed", -0.15, BASE)),
          ToolKind.SHOVEL, List.of(new AttrSpec("block_break_speed", -0.10, BASE)),
          ToolKind.AXE, List.of(new AttrSpec("attack_speed", -0.15, TOTAL))),
      Map.of(ToolKind.HOE, 2.0));

  private static final Map<OreType, OreProfile> PROFILES = new EnumMap<>(Map.of(
      OreType.CELERITA, CELERITA,
      OreType.BRASITA, BRASITA,
      OreType.VITALITA, VITALITA,
      OreType.PLUMINITA, PLUMINITA,
      OreType.ZEFIRITA, ZEFIRITA,
      OreType.UMBRITA, UMBRITA));

  private OreProfiles() {}

  public static Optional<OreProfile> of(OreType ore) {
    return Optional.ofNullable(PROFILES.get(ore));
  }
}
