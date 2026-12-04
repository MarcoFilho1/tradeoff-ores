package io.github.marcofilho1.tradeoffores.core;

import java.util.Locale;

public enum OreType {
  CELERITA(0xd98c10, new OreBlockProps(4.5f, 3.0f, "tuff")),
  BRASITA(0xd9531e, new OreBlockProps(3.0f, 3.0f, "stone")),
  VITALITA(0xd94a6a, new OreBlockProps(3.0f, 3.0f, "stone")),
  PLUMINITA(0x9fd3e6, new OreBlockProps(3.0f, 3.0f, "dripstone_block")),
  ZEFIRITA(0x5fd1b0, new OreBlockProps(3.0f, 3.0f, "calcite")),
  UMBRITA(0x7a5fc7, new OreBlockProps(4.5f, 3.0f, "deepslate"));

  private final int color;
  private final OreBlockProps blockProps;

  OreType(int color, OreBlockProps blockProps) {
    this.color = color;
    this.blockProps = blockProps;
  }

  /** Dureza, resistencia e som do bloco de minerio. */
  public OreBlockProps blockProps() {
    return blockProps;
  }

  public String id() {
    return name().toLowerCase(Locale.ROOT);
  }

  /** Cor RGB do nome do minério nas dicas. */
  public int color() {
    return color;
  }
}
