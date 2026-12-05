package io.github.marcofilho1.tradeoffores.core;

/** Efeito especial de armadura que não é atributo. O teto escala como um atributo. */
public record SpecialSpec(String key, double cap) {
  public static final String EXHAUSTION = "exhaustion";
  public static final String DETECTION = "detection";
}
