package io.github.marcofilho1.tradeoffores.gametest;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.world.InteractionResult;

/** Comportamentos das ferramentas fundidas com Celerita: machado, pa, enxada e picareta. */
public class CeleritaToolsGameTest {
	/** Posicao absoluta que o callback de protecao do teste veta. Null fora do teste da enxada. */
	private static volatile BlockPos deniedPos = null;

	static {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			BlockPos denied = deniedPos;
			return denied != null && denied.equals(hit.getBlockPos()) ? InteractionResult.FAIL : InteractionResult.PASS;
		});
	}

	private static ItemStack fused(Item item) {
		ItemStack stack = new ItemStack(item);
		stack.set(ModComponents.FUSION, new Fusion(OreType.CELERITA));
		return stack;
	}

	private static ServerPlayer player(GameTestHelper helper, ItemStack tool) {
		ServerPlayer p = helper.makeMockServerPlayerInLevel();
		p.setGameMode(GameType.SURVIVAL);
		p.setItemSlot(EquipmentSlot.MAINHAND, tool);
		return p;
	}

	private static void breakAt(GameTestHelper helper, ServerPlayer p, BlockPos rel) {
		p.gameMode.destroyBlock(helper.absolutePos(rel));
	}

	/** Tronco de carvalho em (2, 1..height, 2) com folhas naturais em volta do topo. */
	private static void oakTree(GameTestHelper helper, int height) {
		for (int y = 1; y <= height; y++) {
			helper.setBlock(new BlockPos(2, y, 2), Blocks.OAK_LOG);
		}
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx != 0 || dz != 0) {
					helper.setBlock(new BlockPos(2 + dx, height, 2 + dz), Blocks.OAK_LEAVES.defaultBlockState());
				}
			}
		}
		helper.setBlock(new BlockPos(2, height + 1, 2), Blocks.OAK_LEAVES.defaultBlockState());
	}

	private static int countLogs(GameTestHelper helper, int height) {
		int n = 0;
		for (int y = 1; y <= height; y++) {
			if (helper.getBlockState(new BlockPos(2, y, 2)).is(Blocks.OAK_LOG)) n++;
		}
		return n;
	}

	private static int droppedCount(GameTestHelper helper, Item item) {
		int n = 0;
		for (ItemEntity e : helper.getEntities(EntityType.ITEM)) {
			if (e.getItem().is(item)) n += e.getItem().getCount();
		}
		return n;
	}

	@GameTest
	public void machadoDerrubaArvore(GameTestHelper helper) {
		oakTree(helper, 6);
		ServerPlayer p = player(helper, fused(Items.NETHERITE_AXE));
		breakAt(helper, p, new BlockPos(2, 1, 2));
		helper.assertTrue(countLogs(helper, 6) == 0, "todos os 6 troncos deviam cair, sobraram " + countLogs(helper, 6));
		helper.assertTrue(droppedCount(helper, Items.OAK_LOG) == 6, "deviam cair 6 toras, cairam " + droppedCount(helper, Items.OAK_LOG));
		// 1 do tronco quebrado + 1 por tronco extra.
		int damage = p.getMainHandItem().getDamageValue();
		helper.assertTrue(damage == 6, "machado devia gastar 6, gastou " + damage);
		helper.succeed();
	}

	@GameTest
	public void machadoDeFerroParaEmQuatro(GameTestHelper helper) {
		oakTree(helper, 6);
		ServerPlayer p = player(helper, fused(Items.IRON_AXE));
		breakAt(helper, p, new BlockPos(2, 1, 2));
		helper.assertTrue(countLogs(helper, 6) == 2, "ferro derruba 4 de 6, sobraram " + countLogs(helper, 6));
		helper.succeed();
	}

	@GameTest
	public void machadoNaoDerrubaParede(GameTestHelper helper) {
		for (int x = 1; x <= 3; x++) {
			for (int y = 1; y <= 2; y++) {
				helper.setBlock(new BlockPos(x, y, 2), Blocks.OAK_LOG);
			}
		}
		ServerPlayer p = player(helper, fused(Items.NETHERITE_AXE));
		breakAt(helper, p, new BlockPos(1, 1, 2));
		int left = 0;
		for (int x = 1; x <= 3; x++) {
			for (int y = 1; y <= 2; y++) {
				if (helper.getBlockState(new BlockPos(x, y, 2)).is(Blocks.OAK_LOG)) left++;
			}
		}
		helper.assertTrue(left == 5, "parede sem folhas: so 1 tronco devia sair, sobraram " + left);
		helper.succeed();
	}

	/** Parede de carvalho encostada na diagonal do tronco de uma arvore com folhas naturais. */
	@GameTest
	public void machadoNaoDerrubaParedeEncostadaNaArvore(GameTestHelper helper) {
		oakTree(helper, 6);
		// Parede em z = 1, x = 3..5, 2 de altura: (3, y, 1) toca o tronco (2, y, 2) na diagonal.
		for (int x = 3; x <= 5; x++) {
			for (int y = 1; y <= 2; y++) {
				helper.setBlock(new BlockPos(x, y, 1), Blocks.OAK_LOG);
			}
		}
		ServerPlayer p = player(helper, fused(Items.NETHERITE_AXE));
		breakAt(helper, p, new BlockPos(5, 1, 1));
		int wall = 0;
		for (int x = 3; x <= 5; x++) {
			for (int y = 1; y <= 2; y++) {
				if (helper.getBlockState(new BlockPos(x, y, 1)).is(Blocks.OAK_LOG)) wall++;
			}
		}
		helper.assertTrue(wall == 5, "so 1 tronco da parede devia sair, sobraram " + wall);
		helper.assertTrue(countLogs(helper, 6) == 6, "a arvore devia ficar inteira, sobraram " + countLogs(helper, 6));
		helper.succeed();
	}

	/** Carvalho de 10 troncos com folhas so no topo: a netherite derruba os 8 de baixo. */
	@GameTest
	public void machadoDerrubaCarvalhoAlto(GameTestHelper helper) {
		oakTree(helper, 10);
		ServerPlayer p = player(helper, fused(Items.NETHERITE_AXE));
		breakAt(helper, p, new BlockPos(2, 1, 2));
		helper.assertTrue(countLogs(helper, 10) == 2, "deviam cair 8 de 10, sobraram " + countLogs(helper, 10));
		helper.assertBlockPresent(Blocks.OAK_LOG, new BlockPos(2, 10, 2));
		helper.succeed();
	}

	/** Outra madeira encostada no tronco nao cai junto. */
	@GameTest
	public void machadoSoDerrubaOMesmoTronco(GameTestHelper helper) {
		oakTree(helper, 6);
		helper.setBlock(new BlockPos(3, 2, 2), Blocks.BIRCH_LOG);
		ServerPlayer p = player(helper, fused(Items.NETHERITE_AXE));
		breakAt(helper, p, new BlockPos(2, 1, 2));
		helper.assertTrue(countLogs(helper, 6) == 0, "o carvalho devia cair inteiro");
		helper.assertBlockPresent(Blocks.BIRCH_LOG, new BlockPos(3, 2, 2));
		helper.succeed();
	}

	@GameTest
	public void machadoAgachadoQuebraUm(GameTestHelper helper) {
		oakTree(helper, 6);
		ServerPlayer p = player(helper, fused(Items.NETHERITE_AXE));
		p.setShiftKeyDown(true);
		breakAt(helper, p, new BlockPos(2, 1, 2));
		helper.assertTrue(countLogs(helper, 6) == 5, "agachado so 1 tronco sai, sobraram " + countLogs(helper, 6));
		helper.succeed();
	}

	@GameTest
	public void paQuebraDoisBlocos(GameTestHelper helper) {
		helper.setBlock(new BlockPos(2, 1, 2), Blocks.DIRT);
		helper.setBlock(new BlockPos(2, 2, 2), Blocks.DIRT);
		ServerPlayer p = player(helper, fused(Items.DIAMOND_SHOVEL));
		breakAt(helper, p, new BlockPos(2, 1, 2));
		helper.assertBlockPresent(Blocks.AIR, new BlockPos(2, 2, 2));
		helper.assertTrue(droppedCount(helper, Items.DIRT) == 2, "deviam cair 2 terras, cairam " + droppedCount(helper, Items.DIRT));
		helper.succeed();
	}

	@GameTest
	public void paNaoQuebraPedraEmCima(GameTestHelper helper) {
		helper.setBlock(new BlockPos(2, 1, 2), Blocks.DIRT);
		helper.setBlock(new BlockPos(2, 2, 2), Blocks.STONE);
		ServerPlayer p = player(helper, fused(Items.DIAMOND_SHOVEL));
		breakAt(helper, p, new BlockPos(2, 1, 2));
		helper.assertBlockPresent(Blocks.STONE, new BlockPos(2, 2, 2));
		helper.succeed();
	}

	@GameTest
	public void paAgachadaQuebraUm(GameTestHelper helper) {
		helper.setBlock(new BlockPos(2, 1, 2), Blocks.DIRT);
		helper.setBlock(new BlockPos(2, 2, 2), Blocks.DIRT);
		ServerPlayer p = player(helper, fused(Items.DIAMOND_SHOVEL));
		p.setShiftKeyDown(true);
		breakAt(helper, p, new BlockPos(2, 1, 2));
		helper.assertBlockPresent(Blocks.DIRT, new BlockPos(2, 2, 2));
		helper.succeed();
	}

	private static void dirtPatch(GameTestHelper helper) {
		for (int x = 1; x <= 3; x++) {
			for (int z = 1; z <= 3; z++) {
				helper.setBlock(new BlockPos(x, 1, z), Blocks.DIRT);
			}
		}
	}

	private static void till(GameTestHelper helper, ServerPlayer p, BlockPos rel) {
		BlockPos abs = helper.absolutePos(rel);
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
		p.getMainHandItem().useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, hit));
	}

	private static int countFarmland(GameTestHelper helper) {
		int n = 0;
		for (int x = 1; x <= 3; x++) {
			for (int z = 1; z <= 3; z++) {
				if (helper.getBlockState(new BlockPos(x, 1, z)).is(Blocks.FARMLAND)) n++;
			}
		}
		return n;
	}

	@GameTest
	public void enxadaDiamanteAra3x3(GameTestHelper helper) {
		dirtPatch(helper);
		ServerPlayer p = player(helper, fused(Items.DIAMOND_HOE));
		till(helper, p, new BlockPos(2, 1, 2));
		helper.assertTrue(countFarmland(helper) == 9, "3x3 devia arar 9, arou " + countFarmland(helper));
		// 1 por bloco arado, vezes 3.
		int damage = p.getMainHandItem().getDamageValue();
		helper.assertTrue(damage == 27, "enxada devia gastar 27, gastou " + damage);
		helper.succeed();
	}

	/** Os extras da coluna x = 3 ficam dentro da area protegida do spawn; o bloco clicado (x = 2) esta fora. */
	@GameTest
	public void enxadaCeleritaRespeitaSpawn(GameTestHelper helper) {
		dirtPatch(helper);
		ServerPlayer p = player(helper, fused(Items.DIAMOND_HOE));
		int protectedX = helper.absolutePos(new BlockPos(3, 0, 0)).getX();
		SpawnProtectionTestState.whileProtected(p.getUUID(), pos -> pos.getX() >= protectedX,
				() -> till(helper, p, new BlockPos(2, 1, 2)));
		for (int z = 1; z <= 3; z++) {
			helper.assertBlockPresent(Blocks.DIRT, new BlockPos(3, 1, z));
		}
		helper.assertTrue(countFarmland(helper) == 6, "so 6 blocos fora da area protegida deviam arar, aram " + countFarmland(helper));
		helper.succeed();
	}

	@GameTest
	public void enxadaFerroAraLinha(GameTestHelper helper) {
		dirtPatch(helper);
		ServerPlayer p = player(helper, fused(Items.IRON_HOE));
		p.setYRot(0.0f); // olhando para o sul: a linha fica no eixo x
		till(helper, p, new BlockPos(2, 1, 2));
		helper.assertTrue(countFarmland(helper) == 3, "linha devia arar 3, arou " + countFarmland(helper));
		for (int x = 1; x <= 3; x++) {
			helper.assertBlockPresent(Blocks.FARMLAND, new BlockPos(x, 1, 2));
		}
		helper.succeed();
	}

	/** Um mod de protecao veta um bloco da area pelo UseBlockCallback: so esse bloco fica sem arar. */
	@GameTest
	public void enxadaRespeitaProtecaoDeTerreno(GameTestHelper helper) {
		dirtPatch(helper);
		ServerPlayer p = player(helper, fused(Items.DIAMOND_HOE));
		deniedPos = helper.absolutePos(new BlockPos(3, 1, 3));
		try {
			till(helper, p, new BlockPos(2, 1, 2));
		} finally {
			deniedPos = null;
		}
		helper.assertBlockPresent(Blocks.DIRT, new BlockPos(3, 1, 3));
		helper.assertTrue(countFarmland(helper) == 8, "devia arar 8, arou " + countFarmland(helper));
		helper.succeed();
	}

	@GameTest
	public void enxadaAgachadaAraUm(GameTestHelper helper) {
		dirtPatch(helper);
		ServerPlayer p = player(helper, fused(Items.DIAMOND_HOE));
		p.setShiftKeyDown(true);
		till(helper, p, new BlockPos(2, 1, 2));
		helper.assertTrue(countFarmland(helper) == 1, "agachado so 1 bloco, arou " + countFarmland(helper));
		helper.succeed();
	}

	private static void breakStone(GameTestHelper helper, ServerPlayer p) {
		helper.setBlock(new BlockPos(2, 1, 2), Blocks.STONE);
		breakAt(helper, p, new BlockPos(2, 1, 2));
	}

	@GameTest
	public void picaretaGastaDobrado(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.DIAMOND_PICKAXE));
		breakStone(helper, p);
		int damage = p.getMainHandItem().getDamageValue();
		helper.assertTrue(damage == 2, "picareta da Celerita devia gastar 2, gastou " + damage);
		ServerPlayer plain = player(helper, new ItemStack(Items.DIAMOND_PICKAXE));
		breakStone(helper, plain);
		helper.assertTrue(plain.getMainHandItem().getDamageValue() == 1, "picareta comum gasta 1");
		helper.succeed();
	}

	/** Inquebravel vem antes: o dano anulado continua 0 e o que sobra dobra (nunca 1). */
	@GameTest
	public void inquebravelAnulaSemMultiplicar(GameTestHelper helper) {
		ItemStack pick = fused(Items.DIAMOND_PICKAXE);
		pick.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.UNBREAKING), 3);
		ServerPlayer p = player(helper, pick);
		int zeros = 0;
		for (int i = 0; i < 40; i++) {
			int before = p.getMainHandItem().getDamageValue();
			breakStone(helper, p);
			int delta = p.getMainHandItem().getDamageValue() - before;
			helper.assertTrue(delta == 0 || delta == 2, "com Inquebravel o gasto deve ser 0 ou 2, foi " + delta);
			if (delta == 0) zeros++;
		}
		helper.assertTrue(zeros > 0, "Inquebravel III devia anular pelo menos um gasto em 40");
		helper.succeed();
	}
}
