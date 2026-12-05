package io.github.marcofilho1.tradeoffores.fusion;

import io.github.marcofilho1.tradeoffores.TradeoffOres;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class ModRecipes {
	/** Tipo "tradeoff_ores:fusion" nos JSON de receita (RecipeType continua SMITHING). */
	public static final RecipeSerializer<FusionSmithingRecipe> FUSION = Registry.register(
			BuiltInRegistries.RECIPE_SERIALIZER, TradeoffOres.id("fusion"), FusionSmithingRecipe.SERIALIZER);

	private ModRecipes() {}

	/** Chamar na inicializacao do mod para forcar o registro. */
	public static void init() {}
}
