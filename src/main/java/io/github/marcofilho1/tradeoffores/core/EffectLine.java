package io.github.marcofilho1.tradeoffores.core;

/** Uma linha da dica: chave de tradução, valor desta peça e se é benefício (true) ou custo (false). */
public record EffectLine(String translationKey, double value, boolean benefit) {}
