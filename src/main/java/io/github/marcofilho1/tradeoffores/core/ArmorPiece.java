package io.github.marcofilho1.tradeoffores.core;

public enum ArmorPiece {
  CHEST(0.35, 4), LEGS(0.30, 3), HEAD(0.20, 2), FEET(0.15, 2);

  private final double weight;
  private final int ingots;

  ArmorPiece(double weight, int ingots) {
    this.weight = weight;
    this.ingots = ingots;
  }

  public double weight() {
    return weight;
  }

  public int ingots() {
    return ingots;
  }
}
