package io.github.marcofilho1.tradeoffores.gametest;

import java.util.ArrayList;
import java.util.List;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.core.BaseTier;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;
import io.github.marcofilho1.tradeoffores.registry.ModBlocks;
import io.github.marcofilho1.tradeoffores.registry.ModCreativeTab;
import io.github.marcofilho1.tradeoffores.registry.ModItems;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

/** Aba propria do mod e posicoes nas abas do jogo. */
public class CreativeTabGameTest {
	private static final List<String> PIECES = List.of(
			"helmet", "chestplate", "leggings", "boots", "sword", "pickaxe", "axe", "shovel", "hoe");

	private static void rebuild(GameTestHelper helper) {
		var level = helper.getLevel();
		CreativeModeTabs.tryRebuildTabContents(level.enabledFeatures(), true, level.registryAccess());
	}

	private static List<ItemStack> expectedMainTab() {
		List<ItemStack> expected = new ArrayList<>();
		for (OreType ore : OreType.values()) {
			expected.add(new ItemStack(ModBlocks.oreBlock(ore)));
			if (ore == OreType.BRASITA) expected.add(new ItemStack(ModBlocks.deepslateBrasitaOre()));
		}
		for (OreType ore : OreType.values()) expected.add(new ItemStack(ModItems.raw(ore)));
		for (OreType ore : OreType.values()) expected.add(new ItemStack(ModItems.fragment(ore)));
		for (OreType ore : OreType.values()) expected.add(new ItemStack(ModItems.ingot(ore)));
		for (OreType ore : OreType.values()) {
			for (BaseTier tier : BaseTier.values()) {
				for (String piece : PIECES) {
					Item item = BuiltInRegistries.ITEM.getValue(
							Identifier.withDefaultNamespace(tier.name().toLowerCase(java.util.Locale.ROOT) + "_" + piece));
					ItemStack stack = new ItemStack(item);
					stack.set(ModComponents.FUSION, new Fusion(ore));
					expected.add(stack);
				}
			}
		}
		return expected;
	}

	private static String describe(ItemStack stack) {
		Fusion fusion = stack.get(ModComponents.FUSION);
		return BuiltInRegistries.ITEM.getKey(stack.getItem()) + (fusion == null ? "" : "[" + fusion.ore().id() + "]");
	}

	@GameTest
	public void abaPropriaTemTodosOsItensNaOrdem(GameTestHelper helper) {
		rebuild(helper);
		CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(
				ResourceKey.create(Registries.CREATIVE_MODE_TAB, TradeoffOres.id("main")));
		helper.assertTrue(tab != null, "aba tradeoff_ores:main nao registrada");
		helper.assertTrue(tab.getDisplayName().getContents() instanceof TranslatableContents t
				&& t.getKey().equals(ModCreativeTab.TITLE_KEY), "titulo sem a chave " + ModCreativeTab.TITLE_KEY);
		helper.assertTrue(tab.getIconItem().is(ModItems.ingot(OreType.CELERITA)), "icone nao e o lingote de celerita");

		List<ItemStack> actual = new ArrayList<>(tab.getDisplayItems());
		List<ItemStack> expected = expectedMainTab();
		helper.assertTrue(expected.size() == 25 + 162, "esperado mal montado: " + expected.size());
		helper.assertTrue(actual.size() == expected.size(),
				"aba com " + actual.size() + " itens, esperado " + expected.size());
		for (int i = 0; i < expected.size(); i++) {
			helper.assertTrue(ItemStack.isSameItemSameComponents(actual.get(i), expected.get(i)),
					"posicao " + i + ": " + describe(actual.get(i)) + ", esperado " + describe(expected.get(i)));
		}
		helper.succeed();
	}

	private static CreativeModeTab vanilla(ResourceKey<CreativeModeTab> key) {
		return BuiltInRegistries.CREATIVE_MODE_TAB.getValue(key);
	}

	private static void assertRunAfter(GameTestHelper helper, CreativeModeTab tab, ItemLike anchor, List<ItemLike> run) {
		List<ItemStack> items = new ArrayList<>(tab.getDisplayItems());
		int at = -1;
		for (int i = 0; i < items.size(); i++) {
			if (items.get(i).is(anchor.asItem())) { at = i; break; }
		}
		helper.assertTrue(at >= 0, "ancora ausente: " + anchor);
		long modCount = items.stream()
				.filter(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals(TradeoffOres.MOD_ID)).count();
		helper.assertTrue(modCount == run.size(), "itens do mod na aba: " + modCount + ", esperado " + run.size());
		for (int k = 0; k < run.size(); k++) {
			int i = at + 1 + k;
			helper.assertTrue(i < items.size() && items.get(i).is(run.get(k).asItem()),
					"depois de " + anchor + " posicao " + (k + 1) + ": "
							+ (i < items.size() ? describe(items.get(i)) : "fim") + ", esperado " + run.get(k).asItem());
		}
	}

	@GameTest
	public void ingredientesDepoisDoLingoteDeNetherite(GameTestHelper helper) {
		rebuild(helper);
		List<ItemLike> run = new ArrayList<>();
		for (OreType ore : OreType.values()) run.add(ModItems.ingot(ore));
		for (OreType ore : OreType.values()) run.add(ModItems.fragment(ore));
		for (OreType ore : OreType.values()) run.add(ModItems.raw(ore));
		assertRunAfter(helper, vanilla(CreativeModeTabs.INGREDIENTS), Items.NETHERITE_INGOT, run);
		helper.succeed();
	}

	@GameTest
	public void blocosNaturaisDepoisDoMinerioDeDiamanteDeArdosia(GameTestHelper helper) {
		rebuild(helper);
		List<ItemLike> run = new ArrayList<>();
		for (OreType ore : OreType.values()) {
			run.add(ModBlocks.oreBlock(ore));
			if (ore == OreType.BRASITA) run.add(ModBlocks.deepslateBrasitaOre());
		}
		assertRunAfter(helper, vanilla(CreativeModeTabs.NATURAL_BLOCKS), Items.DEEPSLATE_DIAMOND_ORE, run);
		helper.succeed();
	}
}
