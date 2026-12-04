package io.github.marcofilho1.tradeoffores.gametest;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;
import io.github.marcofilho1.tradeoffores.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

/** Usa o SmithingMenu de verdade: coloca itens nos slots, le e retira o resultado. */
public class FusionGameTest {
	private static final BlockPos TABLE = new BlockPos(1, 1, 1);

	private record Bench(ServerPlayer player, SmithingMenu menu) {
		void put(int slot, ItemStack stack) {
			menu.getSlot(slot).set(stack);
		}

		ItemStack result() {
			return menu.getSlot(SmithingMenu.RESULT_SLOT).getItem();
		}

		/** Clica no slot de resultado, como o jogador faz; o item vai para o cursor. */
		ItemStack take() {
			menu.clicked(SmithingMenu.RESULT_SLOT, 0, ContainerInput.PICKUP, player);
			return menu.getCarried();
		}

		ItemStack slot(int slot) {
			return menu.getSlot(slot).getItem();
		}
	}

	private static Bench bench(GameTestHelper helper) {
		helper.setBlock(TABLE, Blocks.SMITHING_TABLE);
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		SmithingMenu menu = new SmithingMenu(1, player.getInventory(),
				ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(TABLE)));
		player.containerMenu = menu;
		return new Bench(player, menu);
	}

	private static ItemStack ingots(int count) {
		return new ItemStack(ModItems.ingot(OreType.CELERITA), count);
	}

	private static ItemStack fused(ItemStack stack, OreType ore) {
		stack.set(ModComponents.FUSION, new Fusion(ore));
		return stack;
	}

	@GameTest
	public void fusaoGastaQuatroLingotes(GameTestHelper helper) {
		Bench b = bench(helper);
		b.put(SmithingMenu.BASE_SLOT, new ItemStack(Items.DIAMOND_CHESTPLATE));
		b.put(SmithingMenu.ADDITIONAL_SLOT, ingots(6));
		helper.assertValueEqual(b.result().get(ModComponents.FUSION), new Fusion(OreType.CELERITA), "fusao no resultado");
		ItemStack taken = b.take();
		helper.assertTrue(taken.is(Items.DIAMOND_CHESTPLATE), "resultado e peitoral de diamante");
		helper.assertValueEqual(taken.get(ModComponents.FUSION), new Fusion(OreType.CELERITA), "fusao no item retirado");
		helper.assertValueEqual(b.slot(SmithingMenu.ADDITIONAL_SLOT).getCount(), 2, "lingotes que sobram");
		helper.assertTrue(b.slot(SmithingMenu.BASE_SLOT).isEmpty(), "base consumida");
		helper.assertTrue(b.result().isEmpty(), "sem novo resultado sem base");
		helper.succeed();
	}

	@GameTest
	public void fusaoSemLingotesSuficientes(GameTestHelper helper) {
		Bench b = bench(helper);
		b.put(SmithingMenu.BASE_SLOT, new ItemStack(Items.DIAMOND_CHESTPLATE));
		b.put(SmithingMenu.ADDITIONAL_SLOT, ingots(3));
		helper.assertTrue(b.result().isEmpty(), "3 lingotes nao bastam para o peitoral");
		helper.succeed();
	}

	@GameTest
	public void fusaoMantemEncantamentos(GameTestHelper helper) {
		Holder<Enchantment> protection = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
				.getOrThrow(Enchantments.PROTECTION);
		ItemStack chest = new ItemStack(Items.DIAMOND_CHESTPLATE);
		chest.enchant(protection, 4);
		Bench b = bench(helper);
		b.put(SmithingMenu.BASE_SLOT, chest);
		b.put(SmithingMenu.ADDITIONAL_SLOT, ingots(4));
		ItemStack taken = b.take();
		helper.assertValueEqual(taken.getEnchantments().getLevel(protection), 4, "Protecao IV mantida");
		helper.assertValueEqual(taken.get(ModComponents.FUSION), new Fusion(OreType.CELERITA), "fusao aplicada");
		helper.assertTrue(b.slot(SmithingMenu.ADDITIONAL_SLOT).isEmpty(), "4 lingotes gastos");
		helper.succeed();
	}

	@GameTest
	public void fusaoNovaSubstitui(GameTestHelper helper) {
		Bench b = bench(helper);
		// a peca ja vem com outra fusao; so a nova deve ficar
		b.put(SmithingMenu.BASE_SLOT, fused(new ItemStack(Items.IRON_SHOVEL), OreType.UMBRITA));
		b.put(SmithingMenu.ADDITIONAL_SLOT, ingots(1));
		ItemStack taken = b.take();
		helper.assertValueEqual(taken.get(ModComponents.FUSION), new Fusion(OreType.CELERITA), "so a nova fusao fica");
		helper.succeed();
	}

	@GameTest
	public void netheriteMantemFusao(GameTestHelper helper) {
		Bench b = bench(helper);
		b.put(SmithingMenu.TEMPLATE_SLOT, new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE));
		b.put(SmithingMenu.BASE_SLOT, fused(new ItemStack(Items.DIAMOND_CHESTPLATE), OreType.CELERITA));
		b.put(SmithingMenu.ADDITIONAL_SLOT, new ItemStack(Items.NETHERITE_INGOT));
		ItemStack taken = b.take();
		helper.assertTrue(taken.is(Items.NETHERITE_CHESTPLATE), "virou peitoral de netherite");
		helper.assertValueEqual(taken.get(ModComponents.FUSION), new Fusion(OreType.CELERITA), "fusao foi junto");
		helper.succeed();
	}
}
