package io.github.marcofilho1.tradeoffores.worldgen;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.core.OreProfiles;
import io.github.marcofilho1.tradeoffores.core.OreType;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;

/** Geracao dos minerios no mundo. Os JSON ficam em data/tradeoff_ores/worldgen. */
public final class ModOreFeatures {
	private ModOreFeatures() {}

	public static ResourceKey<PlacedFeature> placedKey(OreType ore) {
		return ResourceKey.create(Registries.PLACED_FEATURE, TradeoffOres.id("ore_" + ore.id()));
	}

	public static void init() {
		for (OreType ore : OreType.values()) {
			if (OreProfiles.of(ore).isPresent()) {
				BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(),
						GenerationStep.Decoration.UNDERGROUND_ORES, placedKey(ore));
			}
		}
	}
}
