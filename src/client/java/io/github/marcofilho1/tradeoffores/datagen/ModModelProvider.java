package io.github.marcofilho1.tradeoffores.datagen;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.registry.ModBlocks;
import io.github.marcofilho1.tradeoffores.registry.ModItems;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;

public class ModModelProvider extends FabricModelProvider {
	public ModModelProvider(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators generators) {
		ModBlocks.oreBlocks().values().forEach(generators::createTrivialCube);
	}

	@Override
	public void generateItemModels(ItemModelGenerators generators) {
		for (OreType ore : ModBlocks.oreBlocks().keySet()) {
			generators.generateFlatItem(ModItems.raw(ore), ModelTemplates.FLAT_ITEM);
			generators.generateFlatItem(ModItems.fragment(ore), ModelTemplates.FLAT_ITEM);
			generators.generateFlatItem(ModItems.ingot(ore), ModelTemplates.FLAT_ITEM);
		}
	}
}
