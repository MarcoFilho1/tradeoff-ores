package io.github.marcofilho1.tradeoffores.effects;

import java.util.Optional;

import io.github.marcofilho1.tradeoffores.core.OreType;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.GameType;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/**
 * Beneficios de conjunto completo da Brasita, da Vitalita e da Pluminita. Os modificadores usam o
 * prefixo "set/"; o embalo da Celerita ({@code set/celerita_momentum}) e de {@link MiningMomentum}.
 */
public final class SetPerks {
	public static final long VITALITA_COOLDOWN_TICKS = 2400;
	/** Regeneracao I por 5 s. */
	private static final int REGEN_TICKS = 100;
	/** Abaixo de 4 coracoes. */
	private static final float VITALITA_HEALTH_LIMIT = 8.0f;
	private static final int VITALITA_CHECK_INTERVAL = 10;

	private static final Identifier BRASITA_ID = AttributeIds.setModifierId("brasita_knockback");
	private static final Identifier PLUMINITA_ID = AttributeIds.setModifierId("pluminita_fall");

	private SetPerks() {}

	public static void init() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			long now = server.getTickCount();
			if (now % VITALITA_CHECK_INTERVAL == 0) {
				for (ServerPlayer player : server.getPlayerList().getPlayers()) {
					vitalitaCheck(player, now);
				}
			}
		});
	}

	/** Poe os modificadores do conjunto atual e tira os dos outros. Pode rodar quantas vezes quiser. */
	public static void apply(ServerPlayer player, Optional<OreType> fullSet) {
		OreType set = fullSet.orElse(null);
		sync(player, "knockback_resistance", BRASITA_ID,
				set == OreType.BRASITA ? new AttributeModifier(BRASITA_ID, 0.6, AttributeModifier.Operation.ADD_VALUE) : null);
		sync(player, "fall_damage_multiplier", PLUMINITA_ID,
				set == OreType.PLUMINITA ? new AttributeModifier(PLUMINITA_ID, -0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) : null);
	}

	/** Com o conjunto da Vitalita, vida abaixo de 4 coracoes e recarga livre: Regeneracao I. */
	public static void vitalitaCheck(ServerPlayer player, long now) {
		// Antes de tryUse: morto, criativo ou espectador nao gasta a recarga.
		// Le o modo do ServerPlayerGameMode (o que o servidor guarda); o jogador de teste devolve CREATIVE em gameMode().
		GameType mode = player.gameMode.getGameModeForPlayer();
		if (player.isDeadOrDying() || mode == GameType.CREATIVE || mode == GameType.SPECTATOR
				|| PlayerEffectState.fullSet(player).orElse(null) != OreType.VITALITA
				|| player.getHealth() >= VITALITA_HEALTH_LIMIT
				|| !PlayerEffectState.vitalitaCooldown(player).tryUse(now)) {
			return;
		}
		player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, REGEN_TICKS, 0));
	}

	private static void sync(ServerPlayer player, String attributeId, Identifier id, AttributeModifier wanted) {
		Optional<? extends Holder<Attribute>> holder = AttributeIds.holder(attributeId);
		AttributeInstance instance = holder.map(player::getAttribute).orElse(null);
		if (instance == null) {
			return;
		}
		if (wanted == null) {
			instance.removeModifier(id);
		} else if (!wanted.equals(instance.getModifier(id))) {
			instance.addOrUpdateTransientModifier(wanted);
		}
	}
}
