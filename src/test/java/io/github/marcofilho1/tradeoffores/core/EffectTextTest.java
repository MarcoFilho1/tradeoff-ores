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
    assertEquals(new EffectLine(ATTR + "block_break_speed", 0.20, true, AttrOp.ADD_MULTIPLIED_BASE).translationKey(), lines.get(0).translationKey());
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

  @Test void formataNumeros() {
    assertEquals("+28%", EffectText.format(new EffectLine(ATTR + "block_break_speed", 0.28, true, AttrOp.ADD_MULTIPLIED_BASE)));
    assertEquals("−7%", EffectText.format(new EffectLine(ATTR + "movement_speed", -0.07, false, AttrOp.ADD_MULTIPLIED_TOTAL)));
    assertEquals("+12.5%", EffectText.format(new EffectLine(ATTR + "block_break_speed", 0.125, true, AttrOp.ADD_MULTIPLIED_BASE)));
    assertEquals("−1", EffectText.format(new EffectLine(ATTR + "attack_damage", -1.0, false, AttrOp.ADD_VALUE)));
    assertEquals("−15%", EffectText.format(new EffectLine(ATTR + "attack_damage", -0.15, false, AttrOp.ADD_MULTIPLIED_TOTAL)));
    assertEquals("+1.4", EffectText.format(new EffectLine(ATTR + "max_health", 2.8, true, AttrOp.ADD_VALUE)));
    assertEquals("−2", EffectText.format(new EffectLine(ATTR + "max_health", -4.0, false, AttrOp.ADD_VALUE)));
    assertEquals("+0.2", EffectText.format(new EffectLine(ATTR + "jump_strength", 0.2, true, AttrOp.ADD_VALUE)));
    assertEquals("+4", EffectText.format(new EffectLine(ATTR + "safe_fall_distance", 4.0, true, AttrOp.ADD_VALUE)));
    assertEquals("+17.5%", EffectText.format(new EffectLine(EffectText.SPECIAL_PREFIX + "exhaustion", 0.175, false)));
    assertEquals("8%", EffectText.format(new EffectLine(EffectText.SPECIAL_PREFIX + "detection", 0.08, true)));
    assertEquals("2", EffectText.format(new EffectLine(DURABILITY, 2.0, false)));
    assertEquals("80%", EffectText.percent(0.8));
  }

  private static List<EffectLine> armor(OreType ore, BaseTier tier, ArmorPiece piece) {
    return EffectText.lines(ore, tier, Optional.of(piece), Optional.empty());
  }

  private static EffectLine find(List<EffectLine> lines, String keySuffix) {
    return lines.stream().filter(l -> l.translationKey().endsWith(keySuffix)).findFirst().orElseThrow();
  }

  @Test void peitoralNetheriteVitalita() {
    var lines = armor(OreType.VITALITA, BaseTier.NETHERITE, ArmorPiece.CHEST);
    assertEquals(2, lines.size());
    assertEquals(new EffectLine(ATTR + "max_health", 2.8, true, AttrOp.ADD_VALUE), lines.get(0));
    assertEquals("+1.4", EffectText.format(lines.get(0)));
    assertEquals(new EffectLine(EffectText.SPECIAL_PREFIX + "exhaustion", 0.175, false), lines.get(1));
  }

  @Test void capaceteDiamanteUmbritaTemDeteccao() {
    var lines = armor(OreType.UMBRITA, BaseTier.DIAMOND, ArmorPiece.HEAD);
    assertEquals(0.08, find(lines, "detection").value(), 1e-9);
    assertTrue(find(lines, "detection").benefit());
    assertFalse(find(lines, "attack_damage").benefit());
  }

  @Test void pluminitaArmaduraTemPuloQuedaECustoDeProtecao() {
    var lines = armor(OreType.PLUMINITA, BaseTier.NETHERITE, ArmorPiece.CHEST);
    assertEquals(0.07, find(lines, "jump_strength").value(), 1e-9);
    assertEquals(1.4, find(lines, "safe_fall_distance").value(), 1e-9);
    assertEquals(-0.0875, find(lines, "armor").value(), 1e-9);
  }

  @Test void picaretaDiamanteBrasitaTemAreaECusto() {
    var lines = tool(OreType.BRASITA, ToolKind.PICKAXE, BaseTier.DIAMOND);
    assertTrue(lines.stream().anyMatch(l -> l.benefit() && l.translationKey().endsWith("pickaxe_area")));
    var cost = find(lines, "block_break_speed");
    assertFalse(cost.benefit());
    assertEquals(-0.40, cost.value(), 1e-9);
    assertEquals("−40%", EffectText.format(cost));
    assertTrue(tool(OreType.BRASITA, ToolKind.PICKAXE, BaseTier.IRON).stream()
        .anyMatch(l -> l.translationKey().endsWith("pickaxe_line")));
  }

  @Test void machadoBrasitaMostraMultiplicadorDoEscudo() {
    assertEquals(1.8, find(tool(OreType.BRASITA, ToolKind.AXE, BaseTier.DIAMOND), "shield_disable").value(), 1e-9);
  }

  @Test void espadaFerroUmbritaCostasEFrente() {
    var lines = tool(OreType.UMBRITA, ToolKind.SWORD, BaseTier.IRON);
    assertEquals(2, lines.size());
    assertEquals(1.5, find(lines, "sword_back").value(), 1e-9);
    assertTrue(find(lines, "sword_back").benefit());
    assertEquals(0.75, find(lines, "sword_front").value(), 1e-9);
    assertFalse(find(lines, "sword_front").benefit());
  }

  @Test void pocoPluminitaEspadaUsaDamageRules() {
    var lines = tool(OreType.PLUMINITA, ToolKind.SWORD, BaseTier.DIAMOND);
    assertEquals(1.4, find(lines, "sword_air").value(), 1e-9);
    assertEquals(0.85, find(lines, "sword_ground").value(), 1e-9);
  }

  @Test void pluminitaPaMostraRecargaEmSegundos() {
    var line = find(tool(OreType.PLUMINITA, ToolKind.SHOVEL, BaseTier.DIAMOND), "shovel_launch");
    assertEquals(3.75, line.value(), 1e-9);
    assertEquals("3.8", EffectText.format(line));
  }

  @Test void vitalitaPicaretaCuraEmCoracoes() {
    assertEquals(0.4, find(tool(OreType.VITALITA, ToolKind.PICKAXE, BaseTier.DIAMOND), "pickaxe_heal").value(), 1e-9);
  }

  @Test void todoMinerioTemChaveDeConjunto() {
    for (OreType ore : OreType.values()) {
      assertTrue(EffectText.hasSetPerk(ore));
    }
  }

  @Test void linhasSemNumeroNaoTemArgumento() {
    var line = find(tool(OreType.CELERITA, ToolKind.SHOVEL, BaseTier.IRON), "shovel_benefit");
    assertTrue(Double.isNaN(line.value()));
    assertEquals("", EffectText.format(line));
  }

  @Test void todaChaveEmitidaExisteNosArquivosDeIdioma() throws Exception {
    for (String lang : List.of("pt_br", "en_us")) {
      String json = java.nio.file.Files.readString(
          io.github.marcofilho1.tradeoffores.ProjectPaths.resolve("src/main/generated/assets/tradeoff_ores/lang/" + lang + ".json"));
      java.util.Set<String> missing = new java.util.TreeSet<>();
      java.util.function.Consumer<String> check = key -> {
        if (!json.contains("\"" + key + "\"")) missing.add(key);
      };
      for (OreType ore : OreType.values()) {
        check.accept("tradeoff_ores.tooltip.set." + ore.id());
        for (BaseTier tier : BaseTier.values()) {
          for (ToolKind kind : ToolKind.values()) {
            EffectText.lines(ore, tier, Optional.empty(), Optional.of(kind)).forEach(l -> {
              EffectText.format(l);
              check.accept(l.translationKey());
            });
          }
          for (ArmorPiece piece : ArmorPiece.values()) {
            EffectText.lines(ore, tier, Optional.of(piece), Optional.empty()).forEach(l -> {
              EffectText.format(l);
              check.accept(l.translationKey());
            });
          }
        }
      }
      assertTrue(missing.isEmpty(), lang + " sem chaves: " + missing);
    }
  }

  private static List<EffectLine> tool(OreType ore, ToolKind kind, BaseTier tier) {
    return EffectText.lines(ore, tier, Optional.empty(), Optional.of(kind));
  }
}
