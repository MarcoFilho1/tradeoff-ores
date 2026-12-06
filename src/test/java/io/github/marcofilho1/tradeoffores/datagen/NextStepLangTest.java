package io.github.marcofilho1.tradeoffores.datagen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

import io.github.marcofilho1.tradeoffores.ProjectPaths;
import io.github.marcofilho1.tradeoffores.core.NextStep;

/** Dica de proximo passo em duas linhas curtas, com o texto esperado nos dois idiomas. */
class NextStepLangTest {
  /** Limite por linha: a dica cabe na janela de 854 px com escala de interface maior. */
  private static final int MAX_CHARS = 37;

  private static final Map<NextStep, List<String>> PT = Map.of(
      NextStep.RAW, List.of("Coloque na fornalha ou no alto-forno", "para ter 1 fragmento."),
      NextStep.FRAGMENT, List.of("Junte 4 na bancada de trabalho", "para ter 1 lingote."),
      NextStep.INGOT, List.of("Funda na bancada de ferraria com uma", "peça de ferro, diamante ou netherite."));
  private static final Map<NextStep, List<String>> EN = Map.of(
      NextStep.RAW, List.of("Smelt in a furnace or blast furnace", "to get 1 fragment."),
      NextStep.FRAGMENT, List.of("Combine 4 at a crafting table", "to get 1 ingot."),
      NextStep.INGOT, List.of("Fuse at the smithing table with an", "iron, diamond or netherite piece."));

  private static JsonObject lang(String code) throws Exception {
    return JsonParser.parseString(Files.readString(
        ProjectPaths.resolve("src/main/generated/assets/tradeoff_ores/lang/" + code + ".json"))).getAsJsonObject();
  }

  private static void check(String code, Map<NextStep, List<String>> expected) throws Exception {
    JsonObject json = lang(code);
    for (NextStep step : NextStep.values()) {
      List<String> keys = step.translationKeys();
      assertEquals(expected.get(step).size(), keys.size(), code + ": " + step);
      for (int i = 0; i < keys.size(); i++) {
        String key = keys.get(i);
        String text = json.has(key) ? json.get(key).getAsString() : null;
        assertEquals(expected.get(step).get(i), text, code + ": " + key);
        assertTrue(text.length() <= MAX_CHARS, code + ": " + key + " tem " + text.length() + " caracteres");
      }
    }
  }

  @Test void ptBr() throws Exception {
    check("pt_br", PT);
  }

  @Test void enUs() throws Exception {
    check("en_us", EN);
  }

  @Test void osDoisIdiomasTemAsMesmasChaves() throws Exception {
    assertEquals(lang("pt_br").keySet(), lang("en_us").keySet());
  }

  @Test void chaveAntigaDeUmaLinhaSaiu() throws Exception {
    for (String code : List.of("pt_br", "en_us")) {
      JsonObject json = lang(code);
      for (NextStep step : NextStep.values()) {
        String old = "tradeoff_ores.tooltip.next_step." + step.name().toLowerCase(java.util.Locale.ROOT);
        assertTrue(!json.has(old), code + ": " + old);
      }
    }
  }
}
