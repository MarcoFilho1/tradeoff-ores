package io.github.marcofilho1.tradeoffores;

import java.nio.file.Files;
import java.nio.file.Path;

/** Caminhos a partir da pasta do projeto, que o Gradle passa na propriedade project.dir. */
public final class ProjectPaths {
  private ProjectPaths() {}

  public static Path resolve(String relative) {
    String dir = System.getProperty("project.dir");
    if (dir == null || dir.isBlank()) {
      throw new IllegalStateException("propriedade de sistema project.dir ausente; rode os testes pelo Gradle");
    }
    Path path = Path.of(dir).resolve(relative);
    if (!Files.exists(path)) {
      throw new IllegalStateException("caminho nao existe: " + path);
    }
    return path;
  }
}
