package io.github.marcofilho1.tradeoffores.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.registry.ModBlocks;
import io.github.marcofilho1.tradeoffores.registry.ModItems;

import net.minecraft.core.HolderLookup;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;

public class ModLootProvider extends FabricBlockLootSubProvider {
	public ModLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		for (OreType ore : ModBlocks.oreBlocks().keySet()) {
			// bruto com Fortuna; Toque de Seda da o proprio bloco
			add(ModBlocks.oreBlock(ore), createOreDrop(ModBlocks.oreBlock(ore), ModItems.raw(ore)));
		}
		add(ModBlocks.deepslateBrasitaOre(), createOreDrop(ModBlocks.deepslateBrasitaOre(), ModItems.raw(OreType.BRASITA)));
	}
}
