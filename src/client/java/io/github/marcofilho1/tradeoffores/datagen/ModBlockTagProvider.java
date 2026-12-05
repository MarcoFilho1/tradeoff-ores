package io.github.marcofilho1.tradeoffores.datagen;

import java.util.Comparator;
import java.util.concurrent.CompletableFuture;

import io.github.marcofilho1.tradeoffores.registry.ModBlocks;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;

public class ModBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
	public ModBlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected void addTags(HolderLookup.Provider registries) {
		// Ordem alfabetica pelo id, para a saida do datagen ser fixa.
		ModBlocks.allOreBlocks().stream()
				.sorted(Comparator.comparing(block -> BuiltInRegistries.BLOCK.getKey(block).toString()))
				.forEach(block -> {
			valueLookupBuilder(BlockTags.MINEABLE_WITH_PICKAXE).add(block);
			valueLookupBuilder(BlockTags.NEEDS_DIAMOND_TOOL).add(block);
		});
	}
}
