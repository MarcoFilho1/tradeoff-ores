package io.github.marcofilho1.tradeoffores.core;

public enum BaseTier {
  IRON(0.5), DIAMOND(0.8), NETHERITE(1.0);

  private final double strength;

  BaseTier(double strength) {
    this.strength = strength;
  }

  public double strength() {
    return strength;
  }
}
