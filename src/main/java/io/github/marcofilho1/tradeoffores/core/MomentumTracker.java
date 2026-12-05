package io.github.marcofilho1.tradeoffores.core;

/** Embalo de mineracao de um jogador. Java puro: o relogio e o tick do servidor. */
public final class MomentumTracker {
	public static final double STEP = 0.04;
	public static final double MAX = 0.20;
	public static final long TIMEOUT_TICKS = 60;

	private int blocks;
	private long lastBreakTick;

	/** Registra um bloco quebrado no tick dado. Depois do tempo limite, o embalo recomeca. */
	public void onBreak(long tick) {
		if (blocks > 0 && tick - lastBreakTick > TIMEOUT_TICKS) {
			blocks = 0;
		}
		if (blocks < Math.round(MAX / STEP)) {
			blocks++;
		}
		lastBreakTick = tick;
	}

	/** Bonus atual (0 a MAX) no tick dado. */
	public double bonus(long tick) {
		if (blocks == 0 || tick - lastBreakTick > TIMEOUT_TICKS) {
			return 0.0;
		}
		return Math.min(MAX, blocks * STEP);
	}

	public void reset() {
		blocks = 0;
	}
}
