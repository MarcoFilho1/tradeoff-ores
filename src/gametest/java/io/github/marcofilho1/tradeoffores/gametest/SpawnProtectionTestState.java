package io.github.marcofilho1.tradeoffores.gametest;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

import net.minecraft.core.BlockPos;

/**
 * Estado do mixin de teste {@code SpawnProtectionTestMixin}. O servidor de gametest nunca protege o
 * spawn; aqui cada teste liga a protecao so para o seu jogador e so para as posicoes que escolher,
 * entao os outros testes do mesmo lote nao sentem nada.
 */
public final class SpawnProtectionTestState {
	private static final Map<UUID, Predicate<BlockPos>> PROTECTED = new ConcurrentHashMap<>();

	private SpawnProtectionTestState() {}

	/** Roda a acao com as posicoes que passam em {@code area} protegidas para o jogador; desliga no fim. */
	public static void whileProtected(UUID player, Predicate<BlockPos> area, Runnable action) {
		PROTECTED.put(player, area);
		try {
			action.run();
		} finally {
			PROTECTED.remove(player);
		}
	}

	/** Usado pelo mixin: a posicao esta protegida para esse jogador. */
	public static boolean isProtected(UUID player, BlockPos pos) {
		Predicate<BlockPos> area = PROTECTED.get(player);
		return area != null && area.test(pos);
	}
}
