package io.github.marcofilho1.tradeoffores.datagen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.util.Map;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

import io.github.marcofilho1.tradeoffores.ProjectPaths;
import io.github.marcofilho1.tradeoffores.core.NextStep;

/** Dica de proximo passo dos itens intermediarios, com o mesmo texto esperado nos dois idiomas. */
class NextStepLangTest {
  private static final Map<NextStep, String> PT = Map.of(
      NextStep.RAW, "Coloque na fornalha ou no alto-forno para ter 1 fragmento.",
      NextStep.FRAGMENT, "Junte 4 na bancada de trabalho para ter 1 lingote.",
      NextStep.INGOT, "Funda com uma peça de ferro, diamante ou netherite na bancada de ferraria.");
  private static final Map<NextStep, String> EN = Map.of(
      NextStep.RAW, "Smelt in a furnace or blast furnace to get 1 fragment.",
      NextStep.FRAGMENT, "Combine 4 in a crafting table to get 1 ingot.",
      NextStep.INGOT, "Fuse with an iron, diamond or netherite piece at the smithing table.");

  private static JsonObject lang(String code) throws Exception {
    return JsonParser.parseString(Files.readString(
        ProjectPaths.resolve("src/main/generated/assets/tradeoff_ores/lang/" + code + ".json"))).getAsJsonObject();
  }

  private static void check(String code, Map<NextStep, String> expected) throws Exception {
    JsonObject json = lang(code);
    for (NextStep step : NextStep.values()) {
      String key = step.translationKey();
      assertEquals(expected.get(step), json.has(key) ? json.get(key).getAsString() : null, code + ": " + key);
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
}
