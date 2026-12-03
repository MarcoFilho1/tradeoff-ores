package io.github.marcofilho1.tradeoffores.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.registry.ModBlocks;
import io.github.marcofilho1.tradeoffores.registry.ModItems;
import io.github.marcofilho1.tradeoffores.registry.ModTags;

import net.minecraft.core.HolderLookup;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;

public class ModItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
	public ModItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected void addTags(HolderLookup.Provider registries) {
		for (OreType ore : ModBlocks.oreBlocks().keySet()) {
			valueLookupBuilder(ModTags.ingots(ore)).add(ModItems.ingot(ore));
		}
	}
}
