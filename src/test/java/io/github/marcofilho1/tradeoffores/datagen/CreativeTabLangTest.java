package io.github.marcofilho1.tradeoffores.datagen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.util.List;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

import io.github.marcofilho1.tradeoffores.ProjectPaths;

/** Titulo da aba propria do criativo nos dois idiomas. */
class CreativeTabLangTest {
  @Test void tituloDaAbaExisteNosDoisIdiomas() throws Exception {
    for (String lang : List.of("pt_br", "en_us")) {
      JsonObject json = JsonParser.parseString(Files.readString(
          ProjectPaths.resolve("src/main/generated/assets/tradeoff_ores/lang/" + lang + ".json"))).getAsJsonObject();
      assertEquals("Tradeoff Ores",
          json.has("itemGroup.tradeoff_ores.main") ? json.get("itemGroup.tradeoff_ores.main").getAsString() : null,
          lang + ": itemGroup.tradeoff_ores.main");
    }
  }
}
