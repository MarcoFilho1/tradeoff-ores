package io.github.marcofilho1.tradeoffores.gametest;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.registry.ModBlocks;
import io.github.marcofilho1.tradeoffores.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

public class OreBlocksGameTest {
	private static final BlockPos ORE = new BlockPos(1, 1, 1);

	private static ServerPlayer playerWith(GameTestHelper helper, ItemStack tool) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		player.setItemInHand(InteractionHand.MAIN_HAND, tool);
		return player;
	}

	private static void diamondDropsRaw(GameTestHelper helper, OreType type) {
		helper.setBlock(ORE, ModBlocks.oreBlock(type));
		ServerPlayer player = playerWith(helper, new ItemStack(Items.DIAMOND_PICKAXE));
		player.gameMode.destroyBlock(helper.absolutePos(ORE));
		helper.succeedWhen(() -> helper.assertItemEntityPresent(ModItems.raw(type), ORE, 3.0));
	}

	private static void ironDropsNothing(GameTestHelper helper, OreType type) {
		helper.setBlock(ORE, ModBlocks.oreBlock(type));
		ServerPlayer player = playerWith(helper, new ItemStack(Items.IRON_PICKAXE));
		player.gameMode.destroyBlock(helper.absolutePos(ORE));
		helper.runAfterDelay(5, () -> {
			helper.assertItemEntityNotPresent(ModItems.raw(type), ORE, 3.0);
			helper.succeed();
		});
	}

	private static void silkTouchDropsBlock(GameTestHelper helper, OreType type) {
		helper.setBlock(ORE, ModBlocks.oreBlock(type));
		ItemStack pick = new ItemStack(Items.DIAMOND_PICKAXE);
		pick.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
				.getOrThrow(Enchantments.SILK_TOUCH), 1);
		ServerPlayer player = playerWith(helper, pick);
		player.gameMode.destroyBlock(helper.absolutePos(ORE));
		helper.succeedWhen(() -> helper.assertItemEntityPresent(ModBlocks.oreBlock(type).asItem(), ORE, 3.0));
	}

	@GameTest
	public void celeritaComPicaretaDeDiamanteDaBruto(GameTestHelper helper) {
		diamondDropsRaw(helper, OreType.CELERITA);
	}

	@GameTest
	public void celeritaComPicaretaDeFerroNaoDaNada(GameTestHelper helper) {
		ironDropsNothing(helper, OreType.CELERITA);
	}

	@GameTest
	public void celeritaToqueDeSedaDaOBloco(GameTestHelper helper) {
		silkTouchDropsBlock(helper, OreType.CELERITA);
	}

	@GameTest
	public void brasitaComPicaretaDeDiamanteDaBruto(GameTestHelper helper) {
		diamondDropsRaw(helper, OreType.BRASITA);
	}

	@GameTest
	public void brasitaComPicaretaDeFerroNaoDaNada(GameTestHelper helper) {
		ironDropsNothing(helper, OreType.BRASITA);
	}

	@GameTest
	public void brasitaToqueDeSedaDaOBloco(GameTestHelper helper) {
		silkTouchDropsBlock(helper, OreType.BRASITA);
	}

	// Brasita de deepslate: o bloco vem do registro pelo id, para o teste falhar se ele nao existir.
	private static Block deepslateBrasita(GameTestHelper helper) {
		Identifier id = TradeoffOres.id("deepslate_brasita_ore");
		helper.assertTrue(BuiltInRegistries.BLOCK.containsKey(id), "bloco " + id + " nao registrado");
		return BuiltInRegistries.BLOCK.getValue(id);
	}

	@GameTest
	public void brasitaDeDeepslateComPicaretaDeDiamanteDaBruto(GameTestHelper helper) {
		helper.setBlock(ORE, deepslateBrasita(helper));
		ServerPlayer player = playerWith(helper, new ItemStack(Items.DIAMOND_PICKAXE));
		player.gameMode.destroyBlock(helper.absolutePos(ORE));
		helper.succeedWhen(() -> helper.assertItemEntityPresent(ModItems.raw(OreType.BRASITA), ORE, 3.0));
	}

	@GameTest
	public void brasitaDeDeepslateComPicaretaDeFerroNaoDaNada(GameTestHelper helper) {
		helper.setBlock(ORE, deepslateBrasita(helper));
		ServerPlayer player = playerWith(helper, new ItemStack(Items.IRON_PICKAXE));
		player.gameMode.destroyBlock(helper.absolutePos(ORE));
		helper.runAfterDelay(5, () -> {
			helper.assertItemEntityNotPresent(ModItems.raw(OreType.BRASITA), ORE, 3.0);
			helper.succeed();
		});
	}

	@GameTest
	public void brasitaDeDeepslateToqueDeSedaDaOBloco(GameTestHelper helper) {
		Block block = deepslateBrasita(helper);
		helper.setBlock(ORE, block);
		ItemStack pick = new ItemStack(Items.DIAMOND_PICKAXE);
		pick.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
				.getOrThrow(Enchantments.SILK_TOUCH), 1);
		ServerPlayer player = playerWith(helper, pick);
		player.gameMode.destroyBlock(helper.absolutePos(ORE));
		helper.succeedWhen(() -> helper.assertItemEntityPresent(block.asItem(), ORE, 3.0));
	}

	@GameTest
	public void brasitaDeDeepslateTemDureza4e5(GameTestHelper helper) {
		Block block = deepslateBrasita(helper);
		helper.assertTrue(block.defaultBlockState().getDestroySpeed(helper.getLevel(), helper.absolutePos(ORE)) == 4.5f,
				"dureza esperada 4,5");
		helper.assertTrue(block.getExplosionResistance() == 3.0f, "resistencia esperada 3,0");
		helper.succeed();
	}

	@GameTest
	public void vitalitaComPicaretaDeDiamanteDaBruto(GameTestHelper helper) {
		diamondDropsRaw(helper, OreType.VITALITA);
	}

	@GameTest
	public void vitalitaComPicaretaDeFerroNaoDaNada(GameTestHelper helper) {
		ironDropsNothing(helper, OreType.VITALITA);
	}

	@GameTest
	public void vitalitaToqueDeSedaDaOBloco(GameTestHelper helper) {
		silkTouchDropsBlock(helper, OreType.VITALITA);
	}

	@GameTest
	public void pluminitaComPicaretaDeDiamanteDaBruto(GameTestHelper helper) {
		diamondDropsRaw(helper, OreType.PLUMINITA);
	}

	@GameTest
	public void pluminitaComPicaretaDeFerroNaoDaNada(GameTestHelper helper) {
		ironDropsNothing(helper, OreType.PLUMINITA);
	}

	@GameTest
	public void pluminitaToqueDeSedaDaOBloco(GameTestHelper helper) {
		silkTouchDropsBlock(helper, OreType.PLUMINITA);
	}

	@GameTest
	public void zefiritaComPicaretaDeDiamanteDaBruto(GameTestHelper helper) {
		diamondDropsRaw(helper, OreType.ZEFIRITA);
	}

	@GameTest
	public void zefiritaComPicaretaDeFerroNaoDaNada(GameTestHelper helper) {
		ironDropsNothing(helper, OreType.ZEFIRITA);
	}

	@GameTest
	public void zefiritaToqueDeSedaDaOBloco(GameTestHelper helper) {
		silkTouchDropsBlock(helper, OreType.ZEFIRITA);
	}

	@GameTest
	public void umbritaComPicaretaDeDiamanteDaBruto(GameTestHelper helper) {
		diamondDropsRaw(helper, OreType.UMBRITA);
	}

	@GameTest
	public void umbritaComPicaretaDeFerroNaoDaNada(GameTestHelper helper) {
		ironDropsNothing(helper, OreType.UMBRITA);
	}

	@GameTest
	public void umbritaToqueDeSedaDaOBloco(GameTestHelper helper) {
		silkTouchDropsBlock(helper, OreType.UMBRITA);
	}

	@GameTest
	public void geracaoDaCeleritaEstaNoRegistro(GameTestHelper helper) {
		ResourceKey<PlacedFeature> key = ResourceKey.create(Registries.PLACED_FEATURE, TradeoffOres.id("ore_celerita"));
		boolean present = helper.getLevel().registryAccess().lookupOrThrow(Registries.PLACED_FEATURE)
				.get(key).isPresent();
		helper.assertTrue(present, "placed feature tradeoff_ores:ore_celerita ausente");
		helper.succeed();
	}
}
