package io.github.marcofilho1.tradeoffores.gametest;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

/** Quebra blocos como o jogador de teste e confere o embalo de mineracao do conjunto da Celerita. */
public class MomentumGameTest {
	private static final double EPS = 1.0e-9;
	private static final Identifier MOMENTUM_ID = Identifier.fromNamespaceAndPath("tradeoff_ores", "set/celerita_momentum");

	private static ItemStack fused(Item item) {
		ItemStack stack = new ItemStack(item);
		stack.set(ModComponents.FUSION, new Fusion(OreType.CELERITA));
		return stack;
	}

	private static ServerPlayer player(GameTestHelper helper, boolean fullSet) {
		ServerPlayer p = helper.makeMockServerPlayerInLevel();
		p.setGameMode(GameType.SURVIVAL);
		if (fullSet) {
			p.setItemSlot(EquipmentSlot.HEAD, fused(Items.NETHERITE_HELMET));
			p.setItemSlot(EquipmentSlot.CHEST, fused(Items.NETHERITE_CHESTPLATE));
			p.setItemSlot(EquipmentSlot.LEGS, fused(Items.NETHERITE_LEGGINGS));
			p.setItemSlot(EquipmentSlot.FEET, fused(Items.NETHERITE_BOOTS));
			p.doTick();
		}
		return p;
	}

	/** Valor do modificador de embalo, ou 0 se ele nao existe. */
	private static double momentum(ServerPlayer p) {
		AttributeModifier m = p.getAttribute(Attributes.BLOCK_BREAK_SPEED).getModifier(MOMENTUM_ID);
		return m == null ? 0.0 : m.amount();
	}

	private static void near(GameTestHelper helper, double actual, double expected, String what) {
		helper.assertTrue(Math.abs(actual - expected) < EPS, what + ": esperado " + expected + " mas foi " + actual);
	}

	/** Coloca e quebra n blocos do tipo dado, um ao lado do outro, como o jogador. */
	private static void breakBlocks(GameTestHelper helper, ServerPlayer p, net.minecraft.world.level.block.Block block, int n) {
		for (int i = 0; i < n; i++) {
			BlockPos rel = new BlockPos(i, 1, 0);
			helper.setBlock(rel, block);
			p.gameMode.destroyBlock(helper.absolutePos(rel));
		}
	}

	@GameTest
	public void semConjuntoNaoHaEmbalo(GameTestHelper helper) {
		ServerPlayer p = player(helper, false);
		breakBlocks(helper, p, Blocks.STONE, 6);
		near(helper, momentum(p), 0.0, "embalo sem conjunto");
		helper.succeed();
	}

	@GameTest
	public void comConjuntoSobeAteVinte(GameTestHelper helper) {
		ServerPlayer p = player(helper, true);
		breakBlocks(helper, p, Blocks.STONE, 1);
		near(helper, momentum(p), 0.04, "apos 1 bloco");
		breakBlocks(helper, p, Blocks.STONE, 6);
		near(helper, momentum(p), 0.20, "apos 7 blocos");
		helper.succeed();
	}

	@GameTest
	public void gramaNaoConta(GameTestHelper helper) {
		ServerPlayer p = player(helper, true);
		breakBlocks(helper, p, Blocks.SHORT_GRASS, 5);
		helper.assertTrue(p.getAttribute(Attributes.BLOCK_BREAK_SPEED).getModifier(MOMENTUM_ID) == null,
				"grama nao deve criar o modificador de embalo");
		helper.succeed();
	}

	/** Trocar a mao principal refaz os modificadores do mod, mas nao pode apagar o embalo. */
	@GameTest
	public void trocarEquipamentoNaoApagaEmbalo(GameTestHelper helper) {
		ServerPlayer p = player(helper, true);
		breakBlocks(helper, p, Blocks.STONE, 3);
		near(helper, momentum(p), 0.12, "antes de trocar");
		p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_PICKAXE));
		p.doTick();
		near(helper, momentum(p), 0.12, "depois de trocar a mao principal");
		helper.succeed();
	}

	@GameTest
	public void tirarPecaRemoveEmbalo(GameTestHelper helper) {
		ServerPlayer p = player(helper, true);
		breakBlocks(helper, p, Blocks.STONE, 3);
		near(helper, momentum(p), 0.12, "antes de tirar a peca");
		p.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
		p.doTick();
		helper.assertTrue(p.getAttribute(Attributes.BLOCK_BREAK_SPEED).getModifier(MOMENTUM_ID) == null,
				"embalo deve sumir sem o conjunto completo");
		// Vestir de novo nao traz o embalo de volta: ele recomeca do zero.
		p.setItemSlot(EquipmentSlot.FEET, fused(Items.NETHERITE_BOOTS));
		p.doTick();
		near(helper, momentum(p), 0.0, "apos vestir de novo");
		breakBlocks(helper, p, Blocks.STONE, 1);
		near(helper, momentum(p), 0.04, "recomeca em 1 bloco");
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void embaloSomeDepoisDeTresSegundos(GameTestHelper helper) {
		ServerPlayer p = player(helper, true);
		breakBlocks(helper, p, Blocks.STONE, 2);
		near(helper, momentum(p), 0.08, "logo apos quebrar");
		helper.runAfterDelay(70, () -> {
			helper.assertTrue(p.getAttribute(Attributes.BLOCK_BREAK_SPEED).getModifier(MOMENTUM_ID) == null,
					"embalo deve sumir apos 60 ticks sem quebrar");
			helper.succeed();
		});
	}
}
