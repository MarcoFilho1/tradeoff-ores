package io.github.marcofilho1.tradeoffores.core;

/** Recarga de um beneficio de conjunto. Java puro: o relogio e o tick do servidor. */
public final class CooldownTracker {
	private final long cooldownTicks;
	private boolean used;
	private long lastUse;

	public CooldownTracker(long cooldownTicks) {
		this.cooldownTicks = cooldownTicks;
	}

	/** Usa se a recarga acabou; um uso negado nao reinicia a recarga. */
	public boolean tryUse(long now) {
		if (used && now - lastUse < cooldownTicks) {
			return false;
		}
		used = true;
		lastUse = now;
		return true;
	}
}
