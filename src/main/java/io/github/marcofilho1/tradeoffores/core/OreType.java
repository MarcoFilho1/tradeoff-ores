package io.github.marcofilho1.tradeoffores.core;

import java.util.Locale;

public enum OreType {
  CELERITA, BRASITA, VITALITA, PLUMINITA, ZEFIRITA, UMBRITA;

  public String id() {
    return name().toLowerCase(Locale.ROOT);
  }
}
