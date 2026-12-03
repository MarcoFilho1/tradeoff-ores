package io.github.marcofilho1.tradeoffores.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class EffectTextTest {
  private static final String ATTR = "tradeoff_ores.tooltip.attr.";
  private static final String DURABILITY = "tradeoff_ores.tooltip.durability";

  private static List<EffectLine> tool(ToolKind kind, BaseTier tier) {
    return EffectText.lines(OreType.CELERITA, tier, Optional.empty(), Optional.of(kind));
  }

  @Test void peitoralNetheriteCelerita() {
    var lines = EffectText.lines(OreType.CELERITA, BaseTier.NETHERITE, Optional.of(ArmorPiece.CHEST), Optional.empty());
    assertEquals(2, lines.size());
    assertEquals(ATTR + "block_break_speed", lines.get(0).translationKey());
    assertEquals(0.28, lines.get(0).value(), 1e-9);
    assertTrue(lines.get(0).benefit());
    assertEquals(ATTR + "movement_speed", lines.get(1).translationKey());
    assertEquals(-0.07, lines.get(1).value(), 1e-9);
    assertFalse(lines.get(1).benefit());
  }

  @Test void picaretaFerroCelerita() {
    var lines = tool(ToolKind.PICKAXE, BaseTier.IRON);
    assertEquals(2, lines.size());
    assertEquals(new EffectLine(ATTR + "block_break_speed", 0.20, true).translationKey(), lines.get(0).translationKey());
    assertEquals(0.20, lines.get(0).value(), 1e-9);
    assertTrue(lines.get(0).benefit());
    assertEquals(new EffectLine(DURABILITY, 2.0, false), lines.get(1));
  }

  @Test void espadaCeleritaTemBeneficioECustoPeloPerfil() {
    var lines = tool(ToolKind.SWORD, BaseTier.DIAMOND);
    assertEquals(2, lines.size());
    assertEquals(ATTR + "attack_speed", lines.get(0).translationKey());
    assertEquals(0.16, lines.get(0).value(), 1e-9);
    assertTrue(lines.get(0).benefit());
    assertEquals(ATTR + "attack_damage", lines.get(1).translationKey());
    assertEquals(-1.0, lines.get(1).value(), 1e-9);
    assertFalse(lines.get(1).benefit());
  }

  @Test void pa() {
    var lines = tool(ToolKind.SHOVEL, BaseTier.IRON);
    assertEquals(ATTR + "block_break_speed", lines.get(lines.size() - 1).translationKey());
    assertEquals(-0.20, lines.get(lines.size() - 1).value(), 1e-9);
    assertFalse(lines.get(lines.size() - 1).benefit());
    assertTrue(lines.stream().anyMatch(l -> l.benefit() && l.translationKey().endsWith("shovel_benefit")));
  }

  @Test void machadoDerrubaMaisTorasPorBase() {
    assertEquals(4.0, axeLogs(BaseTier.IRON), 1e-9);
    assertEquals(6.0, axeLogs(BaseTier.DIAMOND), 1e-9);
    assertEquals(8.0, axeLogs(BaseTier.NETHERITE), 1e-9);
    assertTrue(tool(ToolKind.AXE, BaseTier.IRON).stream().anyMatch(l -> !l.benefit() && l.translationKey().endsWith("axe_cost")));
  }

  private static double axeLogs(BaseTier tier) {
    return tool(ToolKind.AXE, tier).stream()
        .filter(l -> l.benefit() && l.translationKey().endsWith("axe_benefit"))
        .findFirst().orElseThrow().value();
  }

  @Test void enxadaTemDurabilidadeX3EAreaPorBase() {
    var iron = tool(ToolKind.HOE, BaseTier.IRON);
    assertTrue(iron.contains(new EffectLine(DURABILITY, 3.0, false)));
    assertTrue(iron.stream().anyMatch(l -> l.benefit() && l.translationKey().endsWith("hoe_line")));
    var diamond = tool(ToolKind.HOE, BaseTier.DIAMOND);
    assertTrue(diamond.stream().anyMatch(l -> l.benefit() && l.translationKey().endsWith("hoe_area")));
  }

  @Test void minerioSemPerfilNaoTemLinhas() {
    assertTrue(EffectText.lines(OreType.BRASITA, BaseTier.IRON, Optional.of(ArmorPiece.HEAD), Optional.empty()).isEmpty());
  }

  @Test void formataNumeros() {
    assertEquals("+28%", EffectText.format(new EffectLine(ATTR + "block_break_speed", 0.28, true)));
    assertEquals("−7%", EffectText.format(new EffectLine(ATTR + "movement_speed", -0.07, false)));
    assertEquals("+12.5%", EffectText.format(new EffectLine(ATTR + "block_break_speed", 0.125, true)));
    assertEquals("−1", EffectText.format(new EffectLine(ATTR + "attack_damage", -1.0, false)));
    assertEquals("2", EffectText.format(new EffectLine(DURABILITY, 2.0, false)));
    assertEquals("80%", EffectText.percent(0.8));
  }
}
