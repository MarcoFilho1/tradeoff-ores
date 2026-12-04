package io.github.marcofilho1.tradeoffores.core;

public enum ToolKind {
  PICKAXE(3), AXE(3), SHOVEL(1), HOE(2), SWORD(2);

  private final int ingots;

  ToolKind(int ingots) {
    this.ingots = ingots;
  }

  public int ingots() {
    return ingots;
  }
}
