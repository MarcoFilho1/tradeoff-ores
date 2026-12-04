package io.github.marcofilho1.tradeoffores.gametest;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.registry.ModBlocks;
import io.github.marcofilho1.tradeoffores.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

public class CeleritaOreGameTest {
	private static final BlockPos ORE = new BlockPos(1, 1, 1);

	private static ServerPlayer playerWith(GameTestHelper helper, ItemStack tool) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		player.setItemInHand(InteractionHand.MAIN_HAND, tool);
		return player;
	}

	private static Block ore() {
		return ModBlocks.oreBlock(OreType.CELERITA);
	}

	@GameTest
	public void minerioComPicaretaDeDiamanteDaFragmento(GameTestHelper helper) {
		helper.setBlock(ORE, ore());
		ServerPlayer player = playerWith(helper, new ItemStack(Items.DIAMOND_PICKAXE));
		player.gameMode.destroyBlock(helper.absolutePos(ORE));
		helper.succeedWhen(() -> helper.assertItemEntityPresent(ModItems.raw(OreType.CELERITA), ORE, 3.0));
	}

	@GameTest
	public void minerioComPicaretaDeFerroNaoDaNada(GameTestHelper helper) {
		helper.setBlock(ORE, ore());
		ServerPlayer player = playerWith(helper, new ItemStack(Items.IRON_PICKAXE));
		player.gameMode.destroyBlock(helper.absolutePos(ORE));
		helper.runAfterDelay(5, () -> {
			helper.assertItemEntityNotPresent(ModItems.raw(OreType.CELERITA), ORE, 3.0);
			helper.succeed();
		});
	}

	@GameTest
	public void toqueDeSedaDaOBloco(GameTestHelper helper) {
		helper.setBlock(ORE, ore());
		ItemStack pick = new ItemStack(Items.DIAMOND_PICKAXE);
		pick.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
				.getOrThrow(Enchantments.SILK_TOUCH), 1);
		ServerPlayer player = playerWith(helper, pick);
		player.gameMode.destroyBlock(helper.absolutePos(ORE));
		helper.succeedWhen(() -> helper.assertItemEntityPresent(ore().asItem(), ORE, 3.0));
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
