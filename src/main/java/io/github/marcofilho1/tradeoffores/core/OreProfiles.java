package io.github.marcofilho1.tradeoffores.core;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class OreProfiles {
  private static final OreProfile CELERITA = new OreProfile(
      List.of(new AttrSpec("block_break_speed", 0.80, AttrOp.ADD_MULTIPLIED_BASE)),
      List.of(new AttrSpec("movement_speed", -0.20, AttrOp.ADD_MULTIPLIED_TOTAL)),
      Map.of(
          ToolKind.PICKAXE, List.of(new AttrSpec("block_break_speed", 0.40, AttrOp.ADD_MULTIPLIED_BASE)),
          ToolKind.SWORD, List.of(new AttrSpec("attack_speed", 0.20, AttrOp.ADD_MULTIPLIED_TOTAL))),
      Map.of(
          ToolKind.SHOVEL, List.of(new AttrSpec("block_break_speed", -0.20, AttrOp.ADD_MULTIPLIED_BASE)),
          ToolKind.SWORD, List.of(new AttrSpec("attack_damage", -1.0, AttrOp.ADD_VALUE))),
      Map.of(ToolKind.PICKAXE, 2.0, ToolKind.HOE, 3.0));

  private OreProfiles() {}

  public static Optional<OreProfile> of(OreType ore) {
    return ore == OreType.CELERITA ? Optional.of(CELERITA) : Optional.empty();
  }
}
