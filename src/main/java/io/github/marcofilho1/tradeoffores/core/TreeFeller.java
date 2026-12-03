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

  /**
   * Limite de troncos que a busca percorre para procurar folhas. 64 cobre o tronco de um carvalho
   * grande ou de um pinheiro alto (1 tronco por camada, ate ~30 de altura) e 16 camadas de um
   * tronco 2×2. Como a busca so sobe, ela nao se espalha por construcoes ao lado.
   */
  static final int SEARCH_LIMIT = 64;

  private TreeFeller() {}

  public static int maxLogs(BaseTier tier) {
    return switch (tier) {
      case IRON -> 4;
      case DIAMOND -> 6;
      case NETHERITE -> 8;
    };
  }

  /**
   * Troncos ligados a {@code start}, so para cima: dos 26 vizinhos, valem os 9 da camada de cima
   * (reto ou na diagonal, que segue galhos e troncos tortos). Troncos ao lado na mesma altura ou
   * abaixo nao entram, para nao pegar paredes encostadas na arvore. Ordem por camada, ate
   * {@code max}. O {@code start} entra sempre como primeiro (no jogo ele ja foi quebrado). Devolve
   * lista vazia se nenhum tronco percorrido (ate {@link #SEARCH_LIMIT}) toca uma folha natural por
   * uma face. Quem chama decide o que e tronco (no jogo: o mesmo bloco do tronco quebrado).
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
        for (int dz = -1; dz <= 1; dz++) {
          Pos n = p.offset(dx, 1, dz);
          if (!seen.contains(n) && isLog.test(n)) {
            seen.add(n);
            queue.add(n);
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
