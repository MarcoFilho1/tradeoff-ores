package io.github.marcofilho1.tradeoffores.tools;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import io.github.marcofilho1.tradeoffores.core.AreaShape;
import io.github.marcofilho1.tradeoffores.core.BaseTier;
import io.github.marcofilho1.tradeoffores.core.Direction2D;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.core.ToolKind;
import io.github.marcofilho1.tradeoffores.core.TreeFeller;
import io.github.marcofilho1.tradeoffores.core.TreeFeller.Pos;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.FusionTargets;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

/**
 * Comportamentos das ferramentas da Celerita que nao sao atributos:
 * <ul>
 *   <li>machado: derruba ate 4/6/8 troncos do mesmo bloco, ligados para cima (ferro/diamante/
 *       netherite), so se tocam folha natural; cada tronco extra gasta 1 de durabilidade (pela quebra normal) e 0,1 de exaustao;
 *   <li>pa: quebra tambem o bloco de cima, se ela e a ferramenta certa para ele;
 *   <li>enxada: ara uma linha de 3 (ferro) ou 3×3 (diamante e netherite).
 * </ul>
 * Agachado, cada uma age so no bloco alvo. Os blocos extras passam por
 * {@code ServerPlayerGameMode.destroyBlock}: drops, estatisticas, eventos e protecoes valem.
 *
 * <p>Ordem de processamento: o {@code PlayerBlockBreakEvents.AFTER} da Fabric dispara dentro de
 * {@code Block.destroy}, antes do {@code mineBlock}/{@code playerDestroy} do bloco original. Por isso os
 * blocos extras sao tratados antes da durabilidade e dos drops do primeiro bloco. E proposital e
 * foi conferido contra duplicacao de drops (BUSY impede reentrada; cada bloco sai uma vez).
 * Cada posicao extra tambem passa por {@code mayInteract} e {@code mayUseItemAt}; na enxada,
 * tambem pelo {@link UseBlockCallback} (mods de protecao de terreno).
 */
public final class CeleritaToolBehaviors {
	/** Exaustao (fome) por tronco extra derrubado. */
	static final float EXHAUSTION_PER_EXTRA_LOG = 0.1f;

	/** Jogadores no meio de uma quebra/arada extra: as quebras extras nao disparam de novo. */
	private static final Set<UUID> BUSY = new HashSet<>();

	private CeleritaToolBehaviors() {}

	public static void init() {
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (!(player instanceof ServerPlayer serverPlayer) || serverPlayer.isShiftKeyDown()
					|| BUSY.contains(serverPlayer.getUUID())) {
				return;
			}
			ItemStack tool = serverPlayer.getMainHandItem();
			Optional<ToolKind> kind = celeritaToolKind(tool);
			if (kind.isEmpty()) {
				return;
			}
			BUSY.add(serverPlayer.getUUID());
			try {
				switch (kind.get()) {
					case AXE -> fellTree(level, serverPlayer, tool, pos, state);
					case SHOVEL -> breakAbove(level, serverPlayer, tool, pos);
					default -> {}
				}
			} finally {
				BUSY.remove(serverPlayer.getUUID());
			}
		});
	}

	/** Tipo da ferramenta se ela e fundida com Celerita. */
	private static Optional<ToolKind> celeritaToolKind(ItemStack stack) {
		Fusion fusion = stack.get(ModComponents.FUSION);
		if (fusion == null || fusion.ore() != OreType.CELERITA) {
			return Optional.empty();
		}
		return FusionTargets.toolKind(stack.getItem());
	}

	private static void fellTree(Level level, ServerPlayer player, ItemStack tool, BlockPos start, BlockState brokenState) {
		if (!brokenState.is(BlockTags.LOGS)) {
			return;
		}
		BaseTier tier = FusionTargets.tier(tool.getItem()).orElseThrow();
		// So o mesmo bloco do tronco quebrado conta (outra madeira, tora sem casca ou bloco de
		// madeira de uma construcao ao lado ficam).
		Block log = brokenState.getBlock();
		List<Pos> logs = TreeFeller.collect(toPos(start),
				p -> level.getBlockState(toBlockPos(p)).is(log),
				p -> isNaturalLeaf(level.getBlockState(toBlockPos(p))),
				TreeFeller.maxLogs(tier));
		// O primeiro e o tronco que o jogador ja quebrou.
		for (int i = 1; i < logs.size(); i++) {
			BlockPos pos = toBlockPos(logs.get(i));
			if (!toolStillInHand(player, tool)) {
				return;
			}
			if (level.getBlockState(pos).is(log) && breakExtra(level, player, tool, pos, Direction.UP)) {
				player.causeFoodExhaustion(EXHAUSTION_PER_EXTRA_LOG);
			}
		}
	}

	private static void breakAbove(Level level, ServerPlayer player, ItemStack tool, BlockPos pos) {
		if (toolStillInHand(player, tool)) {
			breakExtra(level, player, tool, pos.above(), Direction.UP);
		}
	}

	/**
	 * Quebra um bloco extra pelo caminho normal do jogador, se ele nao e ar, nao e inquebravel e a
	 * ferramenta e a certa para ter o drop.
	 */
	private static boolean breakExtra(Level level, ServerPlayer player, ItemStack tool, BlockPos pos, Direction face) {
		if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, face, tool)) {
			return false;
		}
		BlockState state = level.getBlockState(pos);
		if (state.isAir() || state.getDestroySpeed(level, pos) < 0.0f || !tool.isCorrectToolForDrops(state)) {
			return false;
		}
		return player.gameMode.destroyBlock(pos);
	}

	private static boolean toolStillInHand(ServerPlayer player, ItemStack tool) {
		return !tool.isEmpty() && player.getMainHandItem() == tool;
	}

	private static boolean isNaturalLeaf(BlockState state) {
		return state.is(BlockTags.LEAVES) && state.hasProperty(LeavesBlock.PERSISTENT)
				&& !state.getValue(LeavesBlock.PERSISTENT);
	}

	/**
	 * Chamado pelo mixin depois que {@link HoeItem#useOn} arou o bloco clicado. Ara os outros
	 * blocos da area com o proprio {@code useOn} (som, regra do bloco e 1 de durabilidade cada).
	 */
	public static void afterHoeTill(HoeItem hoe, UseOnContext context) {
		Level level = context.getLevel();
		if (level.isClientSide() || !(context.getPlayer() instanceof ServerPlayer player)
				|| player.isShiftKeyDown() || BUSY.contains(player.getUUID())) {
			return;
		}
		ItemStack tool = context.getItemInHand();
		if (celeritaToolKind(tool).orElse(null) != ToolKind.HOE) {
			return;
		}
		BaseTier tier = FusionTargets.tier(tool.getItem()).orElseThrow();
		BlockPos center = context.getClickedPos();
		List<Pos> area = AreaShape.hoeArea(tier, toPos(center), facing(player));
		BUSY.add(player.getUUID());
		try {
			for (int i = 1; i < area.size(); i++) {
				if (tool.isEmpty()) {
					return;
				}
				BlockPos pos = toBlockPos(area.get(i));
				BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), context.getClickedFace(), pos, false);
				if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, context.getClickedFace(), tool)) {
					continue;
				}
				// Mods de protecao de terreno vetam pelo UseBlockCallback.
				if (UseBlockCallback.EVENT.invoker().interact(player, level, context.getHand(), hit) != InteractionResult.PASS) {
					continue;
				}
				hoe.useOn(new UseOnContext(level, player, context.getHand(), tool, hit));
			}
		} finally {
			BUSY.remove(player.getUUID());
		}
	}

	private static Direction2D facing(ServerPlayer player) {
		return switch (player.getDirection()) {
			case NORTH -> Direction2D.NORTH;
			case EAST -> Direction2D.EAST;
			case WEST -> Direction2D.WEST;
			default -> Direction2D.SOUTH;
		};
	}

	private static Pos toPos(BlockPos pos) {
		return new Pos(pos.getX(), pos.getY(), pos.getZ());
	}

	private static BlockPos toBlockPos(Pos pos) {
		return new BlockPos(pos.x(), pos.y(), pos.z());
	}
}
