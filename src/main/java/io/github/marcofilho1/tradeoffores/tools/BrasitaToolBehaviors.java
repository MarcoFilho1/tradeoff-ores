package io.github.marcofilho1.tradeoffores.tools;

import java.util.List;
import java.util.Optional;

import io.github.marcofilho1.tradeoffores.core.AreaShape;
import io.github.marcofilho1.tradeoffores.core.AreaShape.Face;
import io.github.marcofilho1.tradeoffores.core.BaseTier;
import io.github.marcofilho1.tradeoffores.core.Direction2D;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.core.ToolKind;
import io.github.marcofilho1.tradeoffores.core.ToolNumbers;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.FusionTargets;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;

/**
 * Comportamentos das ferramentas da Brasita que nao sao atributos:
 * <ul>
 *   <li>picareta: depois de quebrar pedra ({@code #minecraft:base_stone_overworld}), quebra a pedra da
 *       mesma tag na area da face mirada (ferro: linha de 3; diamante e netherite: 3×3);
 *   <li>enxada: quebrar uma plantacao madura colhe as maduras da area da enxada; 0,1 de exaustao por
 *       planta extra; nao replanta;
 *   <li>machado: o escudo do alvo fica desligado por {@link ToolNumbers#shieldDisableMultiplier} vezes
 *       o tempo normal (pelo {@code ShieldDisableMixin}).
 * </ul>
 * O empurrao da pa e o dano da espada sao atributos ({@code OreProfiles}). Agachado, picareta e
 * enxada agem so no bloco alvo; os blocos extras passam pelas checagens de {@link AreaBreaking}.
 */
public final class BrasitaToolBehaviors {
	/** Exaustao (fome) por planta extra colhida. */
	static final float EXHAUSTION_PER_EXTRA_CROP = 0.1f;

	private BrasitaToolBehaviors() {}

	public static void init() {
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (!(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)
					|| AreaBreaking.skip(serverPlayer)) {
				return;
			}
			ItemStack tool = serverPlayer.getMainHandItem();
			Optional<ToolKind> kind = brasitaToolKind(tool);
			if (kind.isEmpty()) {
				return;
			}
			AreaBreaking.runBusy(serverPlayer, () -> {
				switch (kind.get()) {
					case PICKAXE -> breakStoneArea(serverLevel, serverPlayer, tool, pos, state);
					case HOE -> harvestArea(serverLevel, serverPlayer, tool, pos, state);
					default -> {}
				}
			});
		});
	}

	/** Tipo da ferramenta se ela e fundida com Brasita. */
	private static Optional<ToolKind> brasitaToolKind(ItemStack stack) {
		Fusion fusion = stack.get(ModComponents.FUSION);
		if (fusion == null || fusion.ore() != OreType.BRASITA) {
			return Optional.empty();
		}
		return FusionTargets.toolKind(stack.getItem());
	}

	/**
	 * Multiplicador do tempo de escudo desligado para quem ataca com este item: o da base se e um
	 * machado da Brasita, 1 nos outros casos.
	 */
	public static double shieldDisableMultiplier(LivingEntity attacker) {
		ItemStack weapon = attacker.getMainHandItem();
		if (brasitaToolKind(weapon).orElse(null) != ToolKind.AXE) {
			return 1.0;
		}
		return FusionTargets.tier(weapon.getItem()).map(ToolNumbers::shieldDisableMultiplier).orElse(1.0);
	}

	private static void breakStoneArea(ServerLevel level, ServerPlayer player, ItemStack tool, BlockPos center,
			BlockState brokenState) {
		if (!brokenState.is(BlockTags.BASE_STONE_OVERWORLD)) {
			return;
		}
		BaseTier tier = FusionTargets.tier(tool.getItem()).orElseThrow();
		List<BlockPos> extra = AreaShape.faceArea(tier, AreaBreaking.toPos(center), toFace(aimedFace(player, center)))
				.stream().skip(1).map(AreaBreaking::toBlockPos).toList();
		AreaBreaking.breakExtra(player, level, tool, extra,
				state -> state.is(BlockTags.BASE_STONE_OVERWORLD) && tool.isCorrectToolForDrops(state));
	}

	/**
	 * Face do bloco (ja quebrado) que o raio de mira do jogador atinge, como se o bloco fosse inteiro.
	 * Se o raio nao passa pelo bloco, usa o eixo principal do olhar.
	 */
	private static Direction aimedFace(ServerPlayer player, BlockPos pos) {
		Vec3 eye = player.getEyePosition();
		Vec3 look = player.getViewVector(1.0f);
		Vec3 end = eye.add(look.scale(player.blockInteractionRange() + 1.0));
		BlockHitResult hit = Shapes.block().clip(eye, end, pos);
		if (hit != null) {
			return hit.getDirection();
		}
		return Direction.getApproximateNearest(look).getOpposite();
	}

	private static Face toFace(Direction direction) {
		return switch (direction) {
			case UP -> Face.UP;
			case DOWN -> Face.DOWN;
			case NORTH -> Face.NORTH;
			case SOUTH -> Face.SOUTH;
			case EAST -> Face.EAST;
			case WEST -> Face.WEST;
		};
	}

	private static void harvestArea(ServerLevel level, ServerPlayer player, ItemStack tool, BlockPos center,
			BlockState brokenState) {
		if (!isMatureCrop(brokenState)) {
			return;
		}
		BaseTier tier = FusionTargets.tier(tool.getItem()).orElseThrow();
		List<BlockPos> extra = AreaShape.hoeArea(tier, AreaBreaking.toPos(center), facing(player))
				.stream().skip(1).map(AreaBreaking::toBlockPos).toList();
		int harvested = AreaBreaking.breakExtra(player, level, tool, extra, BrasitaToolBehaviors::isMatureCrop);
		player.causeFoodExhaustion(EXHAUSTION_PER_EXTRA_CROP * harvested);
	}

	private static boolean isMatureCrop(BlockState state) {
		return state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state);
	}

	private static Direction2D facing(ServerPlayer player) {
		return switch (player.getDirection()) {
			case NORTH -> Direction2D.NORTH;
			case EAST -> Direction2D.EAST;
			case WEST -> Direction2D.WEST;
			default -> Direction2D.SOUTH;
		};
	}
}
