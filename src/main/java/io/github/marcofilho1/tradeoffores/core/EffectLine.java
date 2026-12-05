package io.github.marcofilho1.tradeoffores.core;

/**
 * Uma linha da dica: chave de tradução, valor desta peça, se é benefício (true) ou custo (false) e a
 * operação do atributo ({@code null} quando a linha não é um atributo). Valor NaN = linha sem número.
 */
public record EffectLine(String translationKey, double value, boolean benefit, AttrOp op) {
  public EffectLine(String translationKey, double value, boolean benefit) {
    this(translationKey, value, benefit, null);
  }
}
