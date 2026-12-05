package io.github.marcofilho1.tradeoffores.tools;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

import io.github.marcofilho1.tradeoffores.core.Direction2D;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.core.ToolKind;
import io.github.marcofilho1.tradeoffores.core.TreeFeller.Pos;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.FusionTargets;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Partes comuns das ferramentas que agem em mais de um bloco: checagens de permissao, quebra dos
 * blocos extras pelo caminho normal do jogador e a trava contra reentrada.
 *
 * <p>Os blocos extras passam por {@code ServerPlayerGameMode.destroyBlock}: drops, estatisticas,
 * eventos ({@code PlayerBlockBreakEvents.BEFORE}, usado por mods de protecao), 1 de durabilidade por
 * bloco e protecoes valem. Antes disso cada posicao passa por {@code mayInteract} (protecao do spawn)
 * e {@code mayUseItemAt}. Blocos inquebraveis e ar ficam.
 */
public final class AreaBreaking {
	/** Jogadores no meio de uma acao em area: as acoes extras nao disparam de novo. */
	private static final Set<UUID> BUSY = new HashSet<>();

	/** Jogadores cujas quebras extras nao contam para o embalo da Celerita (picareta da Brasita). */
	private static final Set<UUID> NO_MOMENTUM = new HashSet<>();

	private AreaBreaking() {}

	/** Verdadeiro se a quebra em andamento e um bloco extra que nao conta para o embalo. */
	public static boolean momentumSuppressed(ServerPlayer player) {
		return NO_MOMENTUM.contains(player.getUUID());
	}

	/** Verdadeiro se a acao em area nao deve rodar: jogador agachado ou ja no meio de outra. */
	public static boolean skip(ServerPlayer player) {
		return player.isShiftKeyDown() || BUSY.contains(player.getUUID());
	}

	/** Roda a acao com a trava ligada para o jogador. Os blocos extras contam para o embalo. */
	public static void runBusy(ServerPlayer player, Runnable action) {
		runBusy(player, true, action);
	}

	/** Roda a acao com a trava ligada; se {@code countsForMomentum} e falso, os extras nao dao embalo. */
	public static void runBusy(ServerPlayer player, boolean countsForMomentum, Runnable action) {
		BUSY.add(player.getUUID());
		if (!countsForMomentum) {
			NO_MOMENTUM.add(player.getUUID());
		}
		try {
			action.run();
		} finally {
			BUSY.remove(player.getUUID());
			NO_MOMENTUM.remove(player.getUUID());
		}
	}

	/** O jogador pode agir nessa posicao (protecao do spawn e permissao de construir). */
	public static boolean mayActAt(ServerPlayer player, Level level, BlockPos pos, Direction face, ItemStack tool) {
		return level.mayInteract(player, pos) && player.mayUseItemAt(pos, face, tool);
	}

	/**
	 * Quebra os blocos extras, na ordem, enquanto a ferramenta continua na mao. Cada um precisa passar
	 * pelas permissoes, nao ser ar nem inquebravel e passar pelo filtro {@code accepts}.
	 *
	 * @return quantos blocos foram quebrados
	 */
	public static int breakExtra(ServerPlayer player, ServerLevel level, ItemStack tool, List<BlockPos> positions,
			Predicate<BlockState> accepts) {
		int broken = 0;
		for (BlockPos pos : positions) {
			if (!toolStillInHand(player, tool)) {
				break;
			}
			if (breakOne(player, level, tool, pos, accepts)) {
				broken++;
			}
		}
		return broken;
	}

	private static boolean breakOne(ServerPlayer player, ServerLevel level, ItemStack tool, BlockPos pos,
			Predicate<BlockState> accepts) {
		if (!mayActAt(player, level, pos, Direction.UP, tool)) {
			return false;
		}
		BlockState state = level.getBlockState(pos);
		if (state.isAir() || state.getDestroySpeed(level, pos) < 0.0f || !accepts.test(state)) {
			return false;
		}
		return player.gameMode.destroyBlock(pos);
	}

	public static boolean toolStillInHand(ServerPlayer player, ItemStack tool) {
		return !tool.isEmpty() && player.getMainHandItem() == tool;
	}

	/** Tipo da ferramenta se o item e uma ferramenta fundida com o minerio dado. */
	public static Optional<ToolKind> fusedToolKind(ItemStack stack, OreType ore) {
		Fusion fusion = stack.get(ModComponents.FUSION);
		if (fusion == null || fusion.ore() != ore) {
			return Optional.empty();
		}
		return FusionTargets.toolKind(stack.getItem());
	}

	/** Direcao horizontal para onde o jogador olha. */
	public static Direction2D facing(ServerPlayer player) {
		return switch (player.getDirection()) {
			case NORTH -> Direction2D.NORTH;
			case EAST -> Direction2D.EAST;
			case WEST -> Direction2D.WEST;
			default -> Direction2D.SOUTH;
		};
	}

	public static Pos toPos(BlockPos pos) {
		return new Pos(pos.getX(), pos.getY(), pos.getZ());
	}

	public static BlockPos toBlockPos(Pos pos) {
		return new BlockPos(pos.x(), pos.y(), pos.z());
	}
}
