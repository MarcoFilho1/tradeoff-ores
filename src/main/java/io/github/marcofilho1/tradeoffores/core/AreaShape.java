package io.github.marcofilho1.tradeoffores.core;

import java.util.ArrayList;
import java.util.List;

import io.github.marcofilho1.tradeoffores.core.TreeFeller.Pos;

/** Area que a enxada da Celerita ara. Java puro. */
public final class AreaShape {
  private AreaShape() {}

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
}
