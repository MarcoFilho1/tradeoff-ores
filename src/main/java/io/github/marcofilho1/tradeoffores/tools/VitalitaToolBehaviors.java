package io.github.marcofilho1.tradeoffores.tools;

import java.util.Optional;
import java.util.function.DoubleSupplier;

import io.github.marcofilho1.tradeoffores.core.BaseTier;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.core.ToolKind;
import io.github.marcofilho1.tradeoffores.core.ToolNumbers;
import io.github.marcofilho1.tradeoffores.effects.PlayerEffectState;
import io.github.marcofilho1.tradeoffores.fusion.FusionTargets;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;

/**
 * Comportamentos das ferramentas da Vitalita que nao sao atributos:
 * <ul>
 *   <li>picareta: quebrar um bloco de {@code #c:ores} cura {@link ToolNumbers#oreHeal}, com recarga de
 *       200 ticks por jogador;
 *   <li>machado: folha de carvalho ou carvalho-escuro pode soltar uma maca extra;
 *   <li>pa: grama pode soltar uma semente de trigo e uma muda de carvalho extras;
 *   <li>enxada: ao arar, cada plantacao proxima (2 blocos na horizontal, 1 na vertical) que ainda nao
 *       esta madura cresce um estagio com {@link ToolNumbers#growChance}; cada alvo passa por
 *       {@link AreaBreaking#mayActAt}. Gasta 0,5 de exaustao so se pelo menos uma dessas plantacoes
 *       (permitida e ainda nao madura) existe, mesmo quando o sorteio falha. Agachado nao cresce nada
 *       (so ara) e nao gasta exaustao. Cresce so {@code CropBlock} (trigo, cenoura, batata,
 *       beterraba...); outros blocos (abobora, frutinha, grama, mudas) ficam como estao;
 *   <li>espada: depois de causar dano corpo a corpo, cura 15% x forca do dano sofrido pelo alvo.
 * </ul>
 * Os sorteios usam {@link #setRandomForTesting}; em producao, o sorteio do nivel. Em modo criativo
 * nada disso dispara.
 */
public final class VitalitaToolBehaviors {
	/** Exaustao (fome) por uso da enxada. */
	static final float HOE_EXHAUSTION = 0.5f;
	/** Parte do dano causado que a espada cura, antes de multiplicar pela forca da base. */
	static final float SWORD_LIFESTEAL = 0.15f;
	private static final int GROW_RADIUS = 2;
	private static final int GROW_HEIGHT = 1;

	/** Troca o sorteio (so testes); {@code null} volta ao do nivel. */
	private static DoubleSupplier randomOverride;

	private VitalitaToolBehaviors() {}

	public static void setRandomForTesting(DoubleSupplier supplier) {
		randomOverride = supplier;
	}

	private static double roll(Level level) {
		return randomOverride != null ? randomOverride.getAsDouble() : level.getRandom().nextDouble();
	}

	public static void init() {
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (!(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)
					|| isCreative(serverPlayer)) {
				return;
			}
			ItemStack tool = serverPlayer.getMainHandItem();
			Optional<ToolKind> kind = vitalitaToolKind(tool);
			if (kind.isEmpty()) {
				return;
			}
			BaseTier tier = FusionTargets.tier(tool.getItem()).orElseThrow();
			switch (kind.get()) {
				case PICKAXE -> healOnOre(serverLevel, serverPlayer, tier, state);
				case AXE -> dropAppleFromLeaves(serverLevel, pos, tier, state);
				case SHOVEL -> dropFromGrass(serverLevel, pos, tier, state);
				default -> {}
			}
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register(VitalitaToolBehaviors::healFromSword);
	}

	/** Le o modo do ServerPlayerGameMode (o que o servidor guarda); o jogador de teste devolve CREATIVE em isCreative(). */
	private static boolean isCreative(ServerPlayer player) {
		return player.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
	}

	private static Optional<ToolKind> vitalitaToolKind(ItemStack stack) {
		return AreaBreaking.fusedToolKind(stack, OreType.VITALITA);
	}

	private static void healOnOre(ServerLevel level, ServerPlayer player, BaseTier tier, BlockState state) {
		if (!state.is(ConventionalBlockTags.ORES) || player.getHealth() >= player.getMaxHealth()
				|| !PlayerEffectState.vitalitaPickaxeCooldown(player).tryUse(level.getServer().getTickCount())) {
			return;
		}
		player.heal((float) ToolNumbers.oreHeal(tier));
	}

	private static void dropAppleFromLeaves(ServerLevel level, BlockPos pos, BaseTier tier, BlockState state) {
		if ((state.is(Blocks.OAK_LEAVES) || state.is(Blocks.DARK_OAK_LEAVES))
				&& roll(level) < ToolNumbers.extraAppleChance(tier)) {
			Block.popResource(level, pos, new ItemStack(Items.APPLE));
		}
	}

	private static void dropFromGrass(ServerLevel level, BlockPos pos, BaseTier tier, BlockState state) {
		if (!state.is(Blocks.GRASS_BLOCK)) {
			return;
		}
		if (roll(level) < ToolNumbers.extraSeedChance(tier)) {
			Block.popResource(level, pos, new ItemStack(Items.WHEAT_SEEDS));
		}
		if (roll(level) < ToolNumbers.extraSaplingChance(tier)) {
			Block.popResource(level, pos, new ItemStack(Items.OAK_SAPLING));
		}
	}

	/** Chamado pelo mixin da enxada depois que {@code HoeItem.useOn} arou o bloco clicado. */
	public static void afterHoeTill(HoeItem hoe, UseOnContext context) {
		if (!(context.getLevel() instanceof ServerLevel level) || !(context.getPlayer() instanceof ServerPlayer player)
				|| isCreative(player) || AreaBreaking.skip(player)) {
			return;
		}
		ItemStack tool = context.getItemInHand();
		if (vitalitaToolKind(tool).orElse(null) != ToolKind.HOE) {
			return;
		}
		BaseTier tier = FusionTargets.tier(tool.getItem()).orElseThrow();
		BlockPos center = context.getClickedPos();
		boolean acted = false;
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-GROW_RADIUS, -GROW_HEIGHT, -GROW_RADIUS),
				center.offset(GROW_RADIUS, GROW_HEIGHT, GROW_RADIUS))) {
			BlockState state = level.getBlockState(pos);
			// Decisao do dono (2026-12-05): a fome so vale quando ha lavoura que a enxada faz crescer.
			if (!(state.getBlock() instanceof CropBlock crop) || crop.isMaxAge(state)
					|| !AreaBreaking.mayActAt(player, level, pos, context.getClickedFace(), tool)) {
				continue;
			}
			acted = true;
			if (roll(level) < ToolNumbers.growChance(tier)) {
				growOneStage(level, pos.immutable(), state);
			}
		}
		if (acted) {
			player.causeFoodExhaustion(HOE_EXHAUSTION);
		}
	}

	/** Sobe um estagio de {@link CropBlock} (trigo, cenoura, batata, beterraba...), se nao esta no maximo. */
	private static void growOneStage(ServerLevel level, BlockPos pos, BlockState state) {
		if (state.getBlock() instanceof CropBlock crop && !crop.isMaxAge(state)) {
			level.setBlock(pos, crop.getStateForAge(crop.getAge(state) + 1), Block.UPDATE_CLIENTS);
		}
	}

	private static void healFromSword(LivingEntity victim, DamageSource source, float baseDamage, float damageTaken,
			boolean blocked) {
		if (blocked || damageTaken <= 0.0f || !source.is(DamageTypes.PLAYER_ATTACK)
				|| !(source.getEntity() instanceof ServerPlayer player) || source.getDirectEntity() != player) {
			return;
		}
		ItemStack weapon = player.getMainHandItem();
		if (vitalitaToolKind(weapon).orElse(null) != ToolKind.SWORD) {
			return;
		}
		BaseTier tier = FusionTargets.tier(weapon.getItem()).orElseThrow();
		player.heal((float) (SWORD_LIFESTEAL * tier.strength() * damageTaken));
	}
}
