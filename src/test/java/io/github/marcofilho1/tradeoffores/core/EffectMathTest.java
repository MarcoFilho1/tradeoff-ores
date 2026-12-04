package io.github.marcofilho1.tradeoffores.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class EffectMathTest {
  private static final AttrKey BREAK = new AttrKey("block_break_speed", AttrOp.ADD_MULTIPLIED_BASE);
  private static final AttrKey MOVE = new AttrKey("movement_speed", AttrOp.ADD_MULTIPLIED_TOTAL);

  private static List<WornPiece> fullSet(OreType ore, BaseTier tier) {
    return List.of(
        new WornPiece(ArmorPiece.HEAD, ore, tier),
        new WornPiece(ArmorPiece.CHEST, ore, tier),
        new WornPiece(ArmorPiece.LEGS, ore, tier),
        new WornPiece(ArmorPiece.FEET, ore, tier));
  }

  @Test void peitoralNetheriteCelerita() {
    var m = EffectMath.armorModifiers(List.of(new WornPiece(ArmorPiece.CHEST, OreType.CELERITA, BaseTier.NETHERITE)));
    assertEquals(0.28, m.get(BREAK), 1e-9);
    assertEquals(-0.07, m.get(MOVE), 1e-9);
  }

  @Test void conjuntoDiamanteCelerita() {
    var worn = fullSet(OreType.CELERITA, BaseTier.DIAMOND);
    var m = EffectMath.armorModifiers(worn);
    assertEquals(0.64, m.get(BREAK), 1e-9);
    assertEquals(-0.20, m.get(MOVE), 1e-9);
    assertEquals(Optional.of(OreType.CELERITA), EffectMath.fullSet(worn));
  }

  @Test void custoNaoDependeDaBase() {
    var m = EffectMath.armorModifiers(List.of(new WornPiece(ArmorPiece.CHEST, OreType.CELERITA, BaseTier.IRON)));
    assertEquals(0.14, m.get(BREAK), 1e-9);
    assertEquals(-0.07, m.get(MOVE), 1e-9);
  }

  @Test void tresPecasNaoFormamConjunto() {
    var worn = fullSet(OreType.CELERITA, BaseTier.IRON).subList(0, 3);
    assertTrue(EffectMath.fullSet(worn).isEmpty());
  }

  @Test void misturaDeMinerios() {
    var worn = List.of(
        new WornPiece(ArmorPiece.HEAD, OreType.CELERITA, BaseTier.NETHERITE),
        new WornPiece(ArmorPiece.CHEST, OreType.CELERITA, BaseTier.NETHERITE),
        new WornPiece(ArmorPiece.LEGS, OreType.CELERITA, BaseTier.NETHERITE),
        new WornPiece(ArmorPiece.FEET, OreType.BRASITA, BaseTier.NETHERITE));
    var m = EffectMath.armorModifiers(worn);
    assertEquals(0.8 * 0.85, m.get(BREAK), 1e-9);
    assertEquals(-0.2 * 0.85, m.get(MOVE), 1e-9);
    assertTrue(EffectMath.fullSet(worn).isEmpty());
  }

  @Test void espadaNetherite() {
    var m = EffectMath.toolModifiers(ToolKind.SWORD, OreType.CELERITA, BaseTier.NETHERITE);
    assertEquals(0.20, m.get(new AttrKey("attack_speed", AttrOp.ADD_MULTIPLIED_TOTAL)), 1e-9);
    assertEquals(-1.0, m.get(new AttrKey("attack_damage", AttrOp.ADD_VALUE)), 1e-9);
    assertEquals(2, m.size());
  }

  @Test void espadaFerroSoMudaBeneficio() {
    var m = EffectMath.toolModifiers(ToolKind.SWORD, OreType.CELERITA, BaseTier.IRON);
    assertEquals(0.10, m.get(new AttrKey("attack_speed", AttrOp.ADD_MULTIPLIED_TOTAL)), 1e-9);
    assertEquals(-1.0, m.get(new AttrKey("attack_damage", AttrOp.ADD_VALUE)), 1e-9);
  }
}
