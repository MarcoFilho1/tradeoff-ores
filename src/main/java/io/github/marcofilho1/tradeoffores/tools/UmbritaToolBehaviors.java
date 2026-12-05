package io.github.marcofilho1.tradeoffores.tools;

import java.util.function.DoubleSupplier;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.core.ToolKind;
import io.github.marcofilho1.tradeoffores.core.ToolNumbers;
import io.github.marcofilho1.tradeoffores.fusion.FusionTargets;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;

/**
 * Comportamentos das ferramentas da Umbrita que nao sao atributos:
 * <ul>
 *   <li>picareta e pa: ao quebrar um bloco, o evento de jogo {@code BLOCK_DESTROY} (o que o sensor de
 *       sculk e o Warden ouvem) nao sai com chance {@link ToolNumbers#silentChance}. O som de quebrar
 *       (evento de nivel 2001) continua. O corte fica em {@code StepVibrationMixin}, o funil de todos os
 *       eventos de jogo do servidor;
 *   <li>machado: o golpe corpo a corpo da Cegueira ao alvo por {@link ToolNumbers#blindTicks};
 *   <li>espada: regra de dano em {@code DamageRules} (pelas costas ou de frente), aplicada por
 *       {@code PlayerAttackDamageMixin};
 *   <li>enxada: uma plantacao ({@code CropBlock}) recebe o tique aleatorio de crescimento mesmo com luz
 *       menor que 9 quando ha um jogador a ate {@link ToolNumbers#darkGrowthRadius} blocos com a enxada
 *       na mao principal (via {@code CropBlockLightMixin}). A chance de crescer continua a do jogo.
 * </ul>
 * O sorteio do silencio usa {@link #setRandomForTesting}; em producao, o sorteio do nivel.
 */
public final class UmbritaToolBehaviors {
	/** Luz minima que o {@code CropBlock.randomTick} do jogo pede para crescer. */
	public static final int CROP_MIN_LIGHT = 9;

	/** Troca o sorteio (so testes); {@code null} volta ao do nivel. */
	private static DoubleSupplier randomOverride;

	private UmbritaToolBehaviors() {}

	public static void setRandomForTesting(DoubleSupplier supplier) {
		randomOverride = supplier;
	}

	public static void init() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register(UmbritaToolBehaviors::blindFromAxe);
	}

	/**
	 * Chamado para cada {@code BLOCK_DESTROY} cuja fonte e um jogador: {@code true} quando o evento deve
	 * sumir (picareta ou pa da Umbrita na mao principal e sorteio menor que {@link ToolNumbers#silentChance}).
	 */
	public static boolean silencesBlockBreak(Player player) {
		ItemStack tool = player.getMainHandItem();
		ToolKind kind = AreaBreaking.fusedToolKind(tool, OreType.UMBRITA).orElse(null);
		if (kind != ToolKind.PICKAXE && kind != ToolKind.SHOVEL) {
			return false;
		}
		double roll = randomOverride != null ? randomOverride.getAsDouble() : player.getRandom().nextDouble();
		return roll < ToolNumbers.silentChance(FusionTargets.tier(tool.getItem()).orElseThrow());
	}

	/**
	 * Luz que o tique aleatorio da plantacao enxerga: a {@code rawBrightness} do jogo, ou
	 * {@link #CROP_MIN_LIGHT} quando ela e menor e ha uma enxada da Umbrita perto. So percorre a lista de
	 * jogadores do nivel quando esta escuro.
	 */
	public static int cropLight(ServerLevel level, BlockPos pos, int rawBrightness) {
		if (rawBrightness >= CROP_MIN_LIGHT) {
			return rawBrightness;
		}
		Vec3 center = Vec3.atCenterOf(pos);
		for (ServerPlayer player : level.players()) {
			if (player.isSpectator()) {
				continue;
			}
			ItemStack tool = player.getMainHandItem();
			if (AreaBreaking.fusedToolKind(tool, OreType.UMBRITA).orElse(null) != ToolKind.HOE) {
				continue;
			}
			int radius = ToolNumbers.darkGrowthRadius(FusionTargets.tier(tool.getItem()).orElseThrow());
			if (player.distanceToSqr(center) <= (double) radius * radius) {
				return CROP_MIN_LIGHT;
			}
		}
		return rawBrightness;
	}

	private static void blindFromAxe(LivingEntity victim, DamageSource source, float baseDamage, float damageTaken,
			boolean blocked) {
		if (blocked || !source.is(DamageTypes.PLAYER_ATTACK) || !(source.getEntity() instanceof ServerPlayer player)
				|| source.getDirectEntity() != player) {
			return;
		}
		ItemStack weapon = player.getMainHandItem();
		if (AreaBreaking.fusedToolKind(weapon, OreType.UMBRITA).orElse(null) != ToolKind.AXE) {
			return;
		}
		int ticks = ToolNumbers.blindTicks(FusionTargets.tier(weapon.getItem()).orElseThrow());
		victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, ticks), player);
	}
}
