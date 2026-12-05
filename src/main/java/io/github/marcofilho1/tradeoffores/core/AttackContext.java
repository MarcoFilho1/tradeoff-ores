package io.github.marcofilho1.tradeoffores.core;

/**
 * Situacao de um golpe corpo a corpo, medida no atacante antes do golpe. Java puro.
 *
 * @param airborne mesmas condicoes do golpe critico do jogo (caindo, fora do chao, sem escada, fora
 *     da agua, sem cegueira, sem montaria)
 * @param fromBehind o atacante esta atras do alvo (regra da Umbrita)
 */
public record AttackContext(boolean airborne, boolean fromBehind) {}
