package io.github.marcofilho1.tradeoffores.core;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/** Guarda a resposta de "isto existe?" por chave; {@link #clear()} esquece tudo (ex.: ao recarregar recursos). */
public final class PresenceCache<K> {
	private final Map<K, Boolean> known = new ConcurrentHashMap<>();
	private final Predicate<K> lookup;

	public PresenceCache(Predicate<K> lookup) {
		this.lookup = lookup;
	}

	public boolean isPresent(K key) {
		return known.computeIfAbsent(key, lookup::test);
	}

	public void clear() {
		known.clear();
	}
}
