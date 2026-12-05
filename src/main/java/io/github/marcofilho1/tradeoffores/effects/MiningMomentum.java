package io.github.marcofilho1.tradeoffores.effects;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import io.github.marcofilho1.tradeoffores.core.MomentumTracker;
import io.github.marcofilho1.tradeoffores.core.OreType;

import io.github.marcofilho1.tradeoffores.tools.AreaBreaking;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

/**
 * Beneficio do conjunto da Celerita: cada bloco duro quebrado em sequencia soma +4% de velocidade
 * de mineracao, ate +20%. O bonus volta a 0 depois de 3 s sem quebrar.
 *
 * <p>O modificador usa o prefixo "set/", que {@link EquipmentEffects} nao apaga ao refazer os
 * modificadores das pecas. Quando o conjunto deixa de estar completo, {@code recompute} chama
 * {@link #reset}.
 */
public final class MiningMomentum {
	private record Entry(ServerPlayer player, MomentumTracker tracker) {}

	private static final Map<UUID, Entry> ENTRIES = new HashMap<>();

	private MiningMomentum() {}

	public static void init() {
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (!(player instanceof ServerPlayer serverPlayer) || state.getDestroySpeed(level, pos) <= 0.0f
					|| AreaBreaking.momentumSuppressed(serverPlayer)) {
				return;
			}
			if (EquipmentEffects.activeFullSet(serverPlayer).orElse(null) != OreType.CELERITA) {
				return;
			}
			long tick = serverPlayer.level().getServer().getTickCount();
			Entry entry = ENTRIES.computeIfAbsent(serverPlayer.getUUID(), id -> new Entry(serverPlayer, new MomentumTracker()));
			entry.tracker().onBreak(tick);
			setModifier(serverPlayer, entry.tracker().bonus(tick));
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> ENTRIES.clear());
		ServerTickEvents.END_SERVER_TICK.register(MiningMomentum::tick);
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> reset(handler.getPlayer()));
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> reset(oldPlayer));
	}

	/** Apaga o rastreador e o modificador do jogador. */
	public static void reset(ServerPlayer player) {
		ENTRIES.remove(player.getUUID());
		setModifier(player, 0.0);
	}

	private static void tick(MinecraftServer server) {
		long tick = server.getTickCount();
		Iterator<Entry> it = ENTRIES.values().iterator();
		while (it.hasNext()) {
			Entry entry = it.next();
			if (entry.player().isRemoved()) {
				it.remove();
				continue;
			}
			double bonus = entry.tracker().bonus(tick);
			if (bonus <= 0.0) {
				setModifier(entry.player(), 0.0);
				it.remove();
			}
		}
	}

	private static void setModifier(ServerPlayer player, double bonus) {
		AttributeInstance instance = player.getAttribute(Attributes.BLOCK_BREAK_SPEED);
		if (instance == null) {
			return;
		}
		if (bonus <= 0.0) {
			instance.removeModifier(AttributeIds.setModifierId("celerita_momentum"));
		} else {
			instance.addOrUpdateTransientModifier(new AttributeModifier(
					AttributeIds.setModifierId("celerita_momentum"), bonus, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
		}
	}
}
