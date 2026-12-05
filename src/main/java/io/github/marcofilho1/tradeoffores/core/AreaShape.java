package io.github.marcofilho1.tradeoffores.core;

import java.util.ArrayList;
import java.util.List;

import io.github.marcofilho1.tradeoffores.core.TreeFeller.Pos;

/** Areas das ferramentas que agem em mais de um bloco. Java puro. */
public final class AreaShape {
  private AreaShape() {}

  /** Face do bloco que o jogador mira. */
  public enum Face { UP, DOWN, NORTH, SOUTH, EAST, WEST }

  /**
   * Ferro: linha de 3 (centro e os dois lados, perpendicular ao olhar). Diamante e netherite: 3×3.
   * O centro vem sempre primeiro.
   */
  public static List<Pos> hoeArea(BaseTier tier, Pos center, Direction2D facing) {
    List<Pos> area = new ArrayList<>();
    area.add(center);
    if (tier == BaseTier.IRON) {
      boolean alongX = facing == Direction2D.NORTH || facing == Direction2D.SOUTH;
      area.add(alongX ? center.offset(-1, 0, 0) : center.offset(0, 0, -1));
      area.add(alongX ? center.offset(1, 0, 0) : center.offset(0, 0, 1));
      return List.copyOf(area);
    }
    for (int dx = -1; dx <= 1; dx++) {
      for (int dz = -1; dz <= 1; dz++) {
        if (dx != 0 || dz != 0) area.add(center.offset(dx, 0, dz));
      }
    }
    return List.copyOf(area);
  }

  /**
   * Area no plano da face mirada. Ferro: linha horizontal de 3. Nas faces laterais a linha corre ao
   * longo da parede; nas faces de cima e de baixo ela segue o olhar, como na enxada (olhar norte ou
   * sul: eixo x; leste ou oeste: eixo z). Diamante e netherite: 3×3 no plano da face. O centro vem
   * sempre primeiro.
   */
  public static List<Pos> faceArea(BaseTier tier, Pos center, Face face, Direction2D facing) {
    // Os dois eixos do plano da face: (ux, uy, uz) e o horizontal; (vx, vy, vz) e o outro.
    int[] u;
    int[] v;
    switch (face) {
      case NORTH, SOUTH -> { u = new int[] {1, 0, 0}; v = new int[] {0, 1, 0}; }
      case EAST, WEST -> { u = new int[] {0, 0, 1}; v = new int[] {0, 1, 0}; }
      default -> {
        boolean alongX = facing == Direction2D.NORTH || facing == Direction2D.SOUTH;
        u = alongX ? new int[] {1, 0, 0} : new int[] {0, 0, 1};
        v = alongX ? new int[] {0, 0, 1} : new int[] {1, 0, 0};
      }
    }
    int vRange = tier == BaseTier.IRON ? 0 : 1;
    List<Pos> area = new ArrayList<>();
    area.add(center);
    for (int a = -1; a <= 1; a++) {
      for (int b = -vRange; b <= vRange; b++) {
        if (a != 0 || b != 0) {
          area.add(center.offset(a * u[0] + b * v[0], a * u[1] + b * v[1], a * u[2] + b * v[2]));
        }
      }
    }
    return List.copyOf(area);
  }
}
