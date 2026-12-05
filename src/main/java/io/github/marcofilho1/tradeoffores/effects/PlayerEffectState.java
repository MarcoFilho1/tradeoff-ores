package io.github.marcofilho1.tradeoffores.effects;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import io.github.marcofilho1.tradeoffores.core.CooldownTracker;
import io.github.marcofilho1.tradeoffores.core.OreType;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

/**
 * Efeitos especiais da armadura (os que nao sao atributo) e o conjunto completo de cada jogador.
 * {@link EquipmentEffects#recompute} preenche; mixins e comportamentos leem. Fica so no servidor:
 * no cliente as leituras dao 0 e vazio, mesmo no mundo de um jogador, onde o UUID e o mesmo.
 */
public final class PlayerEffectState {
	private record Entry(Map<String, Double> specials, Optional<OreType> fullSet) {}

	private static final Entry EMPTY = new Entry(Map.of(), Optional.empty());
	// Escrito na thread do servidor; o cliente do mundo local so chega ate o teste de isClientSide.
	private static final Map<UUID, Entry> ENTRIES = new ConcurrentHashMap<>();
	/** Vida salva maior que a vida carregada: o jogo cortou ao maximo sem os modificadores (temporarios). */
	private static final Map<UUID, Float> LOADED_HEALTH = new ConcurrentHashMap<>();
	/** Recarga da regeneracao do conjunto da Vitalita, uma por jogador. */
	private static final Map<UUID, CooldownTracker> VITALITA_COOLDOWNS = new ConcurrentHashMap<>();
	/** Recarga da cura da picareta da Vitalita, uma por jogador. */
	private static final Map<UUID, CooldownTracker> PICKAXE_COOLDOWNS = new ConcurrentHashMap<>();
	public static final long VITALITA_PICKAXE_COOLDOWN_TICKS = 200;

	private PlayerEffectState() {}

	public static void init() {
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			ENTRIES.remove(handler.getPlayer().getUUID());
			LOADED_HEALTH.remove(handler.getPlayer().getUUID());
			VITALITA_COOLDOWNS.remove(handler.getPlayer().getUUID());
			PICKAXE_COOLDOWNS.remove(handler.getPlayer().getUUID());
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			ENTRIES.clear();
			LOADED_HEALTH.clear();
			VITALITA_COOLDOWNS.clear();
			PICKAXE_COOLDOWNS.clear();
		});
	}

	/** Valor do efeito especial (ex.: {@code SpecialSpec.EXHAUSTION}); 0 sem efeito. */
	public static double special(Player player, String key) {
		return entry(player).specials().getOrDefault(key, 0.0);
	}

	/** Minerio do conjunto completo de armadura fundida que o jogador veste, se houver. */
	public static Optional<OreType> fullSet(Player player) {
		return entry(player).fullSet();
	}

	static void set(ServerPlayer player, Map<String, Double> specials, Optional<OreType> fullSet) {
		if (specials.isEmpty() && fullSet.isEmpty()) {
			ENTRIES.remove(player.getUUID());
		} else {
			ENTRIES.put(player.getUUID(), new Entry(Map.copyOf(specials), fullSet));
		}
	}

	/** Recarga da regeneracao da Vitalita; criada no primeiro uso. */
	static CooldownTracker vitalitaCooldown(ServerPlayer player) {
		return VITALITA_COOLDOWNS.computeIfAbsent(player.getUUID(), id -> new CooldownTracker(SetPerks.VITALITA_COOLDOWN_TICKS));
	}

	/** Recarga da cura da picareta da Vitalita; criada no primeiro uso. */
	public static CooldownTracker vitalitaPickaxeCooldown(ServerPlayer player) {
		return PICKAXE_COOLDOWNS.computeIfAbsent(player.getUUID(), id -> new CooldownTracker(VITALITA_PICKAXE_COOLDOWN_TICKS));
	}

	/** Chamado ao carregar o jogador quando a vida salva passou do maximo de entao. */
	public static void stashLoadedHealth(ServerPlayer player, float savedHealth) {
		LOADED_HEALTH.put(player.getUUID(), savedHealth);
	}

	/** Devolve a vida salva, uma vez, depois que os modificadores voltaram; setHealth nao passa do maximo. */
	static void restoreLoadedHealth(ServerPlayer player) {
		Float saved = LOADED_HEALTH.remove(player.getUUID());
		if (saved != null && saved > player.getHealth()) {
			player.setHealth(saved);
		}
	}

	private static Entry entry(Player player) {
		if (player.level().isClientSide()) {
			return EMPTY;
		}
		return ENTRIES.getOrDefault(player.getUUID(), EMPTY);
	}
}
