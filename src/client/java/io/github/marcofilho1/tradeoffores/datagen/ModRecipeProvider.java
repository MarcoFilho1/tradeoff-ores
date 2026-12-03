package io.github.marcofilho1.tradeoffores.datagen;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.fusion.FusionSmithingRecipe;
import io.github.marcofilho1.tradeoffores.registry.ModBlocks;
import io.github.marcofilho1.tradeoffores.registry.ModItems;
import io.github.marcofilho1.tradeoffores.registry.ModTags;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Recipe;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;

public class ModRecipeProvider extends FabricRecipeProvider {
	public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
		return new RecipeProvider(registries, output) {
			@Override
			public void buildRecipes() {
				for (OreType ore : ModBlocks.oreBlocks().keySet()) {
					var raw = ModItems.raw(ore);
					var fragment = ModItems.fragment(ore);
					var group = ore.id() + "_fragment";
					oreSmelting(List.of(raw), RecipeCategory.MISC, CookingBookCategory.MISC, fragment, 1.0f, 200, group);
					oreBlasting(List.of(raw), RecipeCategory.MISC, CookingBookCategory.MISC, fragment, 1.0f, 100, group);
					shapeless(RecipeCategory.MISC, ModItems.ingot(ore))
							.requires(fragment, 4)
							.unlockedBy(getHasName(fragment), has(fragment))
							.save(output, ore.id() + "_ingot_from_fragments");
					// fusao na mesa de ferraria, sem molde; aceita qualquer item da tag de lingotes do minerio
					output.accept(ResourceKey.create(Registries.RECIPE, TradeoffOres.id("fusion_" + ore.id())),
							new FusionSmithingRecipe(new Recipe.CommonInfo(true), ore, tag(ModTags.ingots(ore))), null);
				}
			}
		};
	}

	@Override
	public String getName() {
		return "Tradeoff Ores recipes";
	}
}
