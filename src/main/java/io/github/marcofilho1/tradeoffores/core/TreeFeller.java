package io.github.marcofilho1.tradeoffores.core;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/** Busca dos troncos ligados para o machado da Celerita. Java puro. */
public final class TreeFeller {
  public record Pos(int x, int y, int z) {
    public Pos offset(int dx, int dy, int dz) {
      return new Pos(x + dx, y + dy, z + dz);
    }
  }

  /** Limite de troncos que a busca percorre para procurar folhas (protege contra estruturas enormes). */
  static final int SEARCH_LIMIT = 256;

  private TreeFeller() {}

  public static int maxLogs(BaseTier tier) {
    return switch (tier) {
      case IRON -> 4;
      case DIAMOND -> 6;
      case NETHERITE -> 8;
    };
  }

  /**
   * Troncos ligados a {@code start} (26 vizinhos), em ordem de distancia, ate {@code max}. O
   * {@code start} entra sempre como primeiro (no jogo ele ja foi quebrado). Devolve lista vazia se
   * nenhum tronco percorrido (ate {@link #SEARCH_LIMIT}) toca uma folha natural por uma face.
   */
  public static List<Pos> collect(Pos start, Predicate<Pos> isLog, Predicate<Pos> isNaturalLeaf, int max) {
    List<Pos> order = new ArrayList<>();
    Set<Pos> seen = new HashSet<>();
    ArrayDeque<Pos> queue = new ArrayDeque<>();
    seen.add(start);
    queue.add(start);
    boolean touchesLeaf = false;
    while (!queue.isEmpty() && order.size() < SEARCH_LIMIT) {
      Pos p = queue.poll();
      order.add(p);
      if (!touchesLeaf && touchesLeaf(p, isNaturalLeaf)) {
        touchesLeaf = true;
      }
      for (int dx = -1; dx <= 1; dx++) {
        for (int dy = -1; dy <= 1; dy++) {
          for (int dz = -1; dz <= 1; dz++) {
            if (dx == 0 && dy == 0 && dz == 0) continue;
            Pos n = p.offset(dx, dy, dz);
            if (!seen.contains(n) && isLog.test(n)) {
              seen.add(n);
              queue.add(n);
            }
          }
        }
      }
    }
    if (!touchesLeaf) {
      return List.of();
    }
    return List.copyOf(order.subList(0, Math.min(max, order.size())));
  }

  private static boolean touchesLeaf(Pos p, Predicate<Pos> isNaturalLeaf) {
    return isNaturalLeaf.test(p.offset(1, 0, 0)) || isNaturalLeaf.test(p.offset(-1, 0, 0))
        || isNaturalLeaf.test(p.offset(0, 1, 0)) || isNaturalLeaf.test(p.offset(0, -1, 0))
        || isNaturalLeaf.test(p.offset(0, 0, 1)) || isNaturalLeaf.test(p.offset(0, 0, -1));
  }
}
