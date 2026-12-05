package io.github.marcofilho1.tradeoffores.datagen;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class GeneratedOrderTest {
  private static final Path ROOT = Path.of("src/main/generated");

  @Test void listasValuesDasTagsEstaoEmOrdemAlfabetica() throws IOException {
    List<Path> tags;
    try (Stream<Path> walk = Files.walk(ROOT)) {
      tags = walk.filter(p -> p.toString().contains("/tags/") && p.toString().endsWith(".json")).toList();
    }
    assertFalse(tags.isEmpty(), "nenhuma tag gerada encontrada");
    for (Path tag : tags) {
      List<String> values = new ArrayList<>();
      try (Reader reader = Files.newBufferedReader(tag)) {
        for (JsonElement e : JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("values")) {
          values.add(e.isJsonPrimitive() ? e.getAsString() : e.getAsJsonObject().get("id").getAsString());
        }
      }
      List<String> sorted = new ArrayList<>(values);
      sorted.sort(null);
      assertEquals(sorted, values, "values fora de ordem em " + tag);
    }
  }
}
