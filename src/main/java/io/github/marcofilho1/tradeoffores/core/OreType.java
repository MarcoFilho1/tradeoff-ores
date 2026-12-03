package io.github.marcofilho1.tradeoffores.core;

import java.util.Locale;

public enum OreType {
  CELERITA(0xd98c10), BRASITA(0xd9531e), VITALITA(0xd94a6a), PLUMINITA(0x9fd3e6), ZEFIRITA(0x5fd1b0), UMBRITA(0x7a5fc7);

  private final int color;

  OreType(int color) {
    this.color = color;
  }

  public String id() {
    return name().toLowerCase(Locale.ROOT);
  }

  /** Cor RGB do nome do minério nas dicas. */
  public int color() {
    return color;
  }
}
