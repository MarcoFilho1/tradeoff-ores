package io.github.marcofilho1.tradeoffores.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.core.BaseTier;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;

/**
 * Aba propria do criativo (tradeoff_ores:main) e lugares nas abas do jogo.
 * Aba propria: blocos de minerio, brutos, fragmentos, lingotes e todas as pecas ja fundidas.
 */
public final class ModCreativeTab {
	public static final ResourceKey<CreativeModeTab> MAIN = ResourceKey.create(Registries.CREATIVE_MODE_TAB, TradeoffOres.id("main"));
	public static final String TITLE_KEY = "itemGroup.tradeoff_ores.main";

	/** Ordem das pecas fundidas dentro de cada minerio e base. */
	private static final List<String> PIECES = List.of(
			"helmet", "chestplate", "leggings", "boots", "sword", "pickaxe", "axe", "shovel", "hoe");

	private ModCreativeTab() {}

	/** Chamar na inicializacao do mod, depois de ModBlocks, ModItems e ModComponents. */
	public static void init() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, MAIN, FabricCreativeModeTab.builder()
				.title(Component.translatable(TITLE_KEY))
				.icon(() -> new ItemStack(ModItems.ingot(OreType.CELERITA)))
				.displayItems((parameters, output) -> output.acceptAll(mainTabStacks()))
				.build());
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output ->
				output.insertAfter(Items.NETHERITE_INGOT, ingredientStacks()));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(output ->
				output.insertAfter(Items.DEEPSLATE_DIAMOND_ORE, oreBlockStacks()));
	}

	/** Blocos de minerio de pedra na ordem dos minerios; a brasita de ardosia logo depois da brasita. */
	private static List<ItemStack> oreBlockStacks() {
		List<ItemStack> stacks = new ArrayList<>();
		for (OreType ore : OreType.values()) {
			stacks.add(new ItemStack(ModBlocks.oreBlock(ore)));
			if (ore == OreType.BRASITA) {
				stacks.add(new ItemStack(ModBlocks.deepslateBrasitaOre()));
			}
		}
		return stacks;
	}

	/** Lingotes, fragmentos e brutos (aba Ingredientes). */
	private static List<ItemStack> ingredientStacks() {
		List<ItemStack> stacks = new ArrayList<>();
		for (OreType ore : OreType.values()) stacks.add(new ItemStack(ModItems.ingot(ore)));
		for (OreType ore : OreType.values()) stacks.add(new ItemStack(ModItems.fragment(ore)));
		for (OreType ore : OreType.values()) stacks.add(new ItemStack(ModItems.raw(ore)));
		return stacks;
	}

	/** Conteudo da aba propria, na ordem de exibicao. */
	private static List<ItemStack> mainTabStacks() {
		List<ItemStack> stacks = oreBlockStacks();
		for (OreType ore : OreType.values()) stacks.add(new ItemStack(ModItems.raw(ore)));
		for (OreType ore : OreType.values()) stacks.add(new ItemStack(ModItems.fragment(ore)));
		for (OreType ore : OreType.values()) stacks.add(new ItemStack(ModItems.ingot(ore)));
		for (OreType ore : OreType.values()) {
			for (BaseTier tier : BaseTier.values()) {
				for (String piece : PIECES) {
					Identifier id = Identifier.withDefaultNamespace(tier.name().toLowerCase(Locale.ROOT) + "_" + piece);
					BuiltInRegistries.ITEM.getOptional(id).ifPresent(item -> {
						ItemStack stack = new ItemStack(item);
						stack.set(ModComponents.FUSION, new Fusion(ore));
						stacks.add(stack);
					});
				}
			}
		}
		return stacks;
	}
}
