package io.github.marcofilho1.tradeoffores.worldgen;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.core.OreType;

import java.util.function.Predicate;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;

/** Geracao dos minerios no mundo. Os JSON ficam em data/tradeoff_ores/worldgen. */
public final class ModOreFeatures {
	private ModOreFeatures() {}

	public static ResourceKey<PlacedFeature> placedKey(OreType ore) {
		return ResourceKey.create(Registries.PLACED_FEATURE, TradeoffOres.id("ore_" + ore.id()));
	}

	/** Biomas onde cada minerio nasce. A Celerita fica em todo o Overworld. */
	public static Predicate<BiomeSelectionContext> biomes(OreType ore) {
		return switch (ore) {
			case CELERITA, BRASITA -> BiomeSelectors.foundInOverworld();
			case VITALITA -> BiomeSelectors.includeByKey(Biomes.LUSH_CAVES);
			case PLUMINITA -> BiomeSelectors.includeByKey(Biomes.DRIPSTONE_CAVES);
			case ZEFIRITA -> BiomeSelectors.includeByKey(Biomes.JAGGED_PEAKS, Biomes.FROZEN_PEAKS, Biomes.STONY_PEAKS);
			case UMBRITA -> BiomeSelectors.includeByKey(Biomes.DEEP_DARK);
		};
	}

	public static void init() {
		NearFluidPlacement.init();
		for (OreType ore : OreType.values()) {
			BiomeModifications.addFeature(biomes(ore), GenerationStep.Decoration.UNDERGROUND_ORES, placedKey(ore));
		}
	}
}
