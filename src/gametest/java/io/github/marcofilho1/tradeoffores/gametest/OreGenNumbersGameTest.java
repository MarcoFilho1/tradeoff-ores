package io.github.marcofilho1.tradeoffores.gametest;

import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.worldgen.ModOreFeatures;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

/**
 * Confere os numeros de geracao aprovados (Plano 3, Task 1) lendo os registros do jogo: count, faixa
 * de altura, filtro de lava da Brasita, alvos da feature e biomas de cada minerio.
 */
public class OreGenNumbersGameTest {
	private static JsonObject placedJson(GameTestHelper helper, OreType ore) {
		var access = helper.getLevel().registryAccess();
		PlacedFeature placed = access.lookupOrThrow(Registries.PLACED_FEATURE)
				.getOrThrow(ModOreFeatures.placedKey(ore)).value();
		JsonElement json = PlacedFeature.DIRECT_CODEC
				.encodeStart(access.createSerializationContext(JsonOps.INSTANCE), placed).getOrThrow();
		return json.getAsJsonObject();
	}

	private static JsonObject modifier(JsonObject placed, String type) {
		for (JsonElement e : placed.getAsJsonArray("placement")) {
			if (e.getAsJsonObject().get("type").getAsString().equals(type)) {
				return e.getAsJsonObject();
			}
		}
		return null;
	}

	private static void checkNumbers(GameTestHelper helper, OreType ore, int count, int minY, int maxY) {
		JsonObject placed = placedJson(helper, ore);
		JsonObject c = modifier(placed, "minecraft:count");
		helper.assertTrue(c != null && c.get("count").getAsInt() == count,
				ore.id() + ": count esperado " + count + ", veio " + c);
		JsonObject h = modifier(placed, "minecraft:height_range");
		helper.assertTrue(h != null, ore.id() + ": sem height_range");
		JsonObject height = h.getAsJsonObject("height");
		int min = height.getAsJsonObject("min_inclusive").get("absolute").getAsInt();
		int max = height.getAsJsonObject("max_inclusive").get("absolute").getAsInt();
		helper.assertTrue(min == minY && max == maxY,
				ore.id() + ": faixa esperada " + minY + ".." + maxY + ", veio " + min + ".." + max);
		helper.succeed();
	}

	@GameTest
	public void celeritaCountEFaixa(GameTestHelper helper) {
		checkNumbers(helper, OreType.CELERITA, 18, -64, 0);
	}

	@GameTest
	public void brasitaCountEFaixa(GameTestHelper helper) {
		checkNumbers(helper, OreType.BRASITA, 48, -64, 64);
	}

	@GameTest
	public void vitalitaCountEFaixa(GameTestHelper helper) {
		checkNumbers(helper, OreType.VITALITA, 64, -64, 64);
	}

	@GameTest
	public void pluminitaCountEFaixa(GameTestHelper helper) {
		checkNumbers(helper, OreType.PLUMINITA, 52, -64, 64);
	}

	@GameTest
	public void zefiritaCountEFaixa(GameTestHelper helper) {
		checkNumbers(helper, OreType.ZEFIRITA, 92, 100, 256);
	}

	@GameTest
	public void umbritaCountEFaixa(GameTestHelper helper) {
		checkNumbers(helper, OreType.UMBRITA, 13, -64, -20);
	}

	@GameTest
	public void brasitaTemFiltroDeLavaComRaio5(GameTestHelper helper) {
		JsonObject near = modifier(placedJson(helper, OreType.BRASITA), "tradeoff_ores:near_fluid");
		helper.assertTrue(near != null, "Brasita sem tradeoff_ores:near_fluid");
		helper.assertTrue(near.get("fluid").getAsString().equals("#minecraft:lava"),
				"fluido esperado #minecraft:lava, veio " + near.get("fluid"));
		helper.assertTrue(near.get("radius").getAsInt() == 5, "raio esperado 5, veio " + near.get("radius"));
		helper.succeed();
	}

	@GameTest
	public void outrosMinerioNaoTemFiltroDeLava(GameTestHelper helper) {
		for (OreType ore : OreType.values()) {
			if (ore != OreType.BRASITA) {
				helper.assertTrue(modifier(placedJson(helper, ore), "tradeoff_ores:near_fluid") == null,
						ore.id() + " nao deveria ter filtro de lava");
			}
		}
		helper.succeed();
	}

	@GameTest
	public void brasitaTemDoisAlvosPedraEDeepslate(GameTestHelper helper) {
		var access = helper.getLevel().registryAccess();
		ConfiguredFeature<?, ?> feature = access.lookupOrThrow(Registries.CONFIGURED_FEATURE)
				.getOrThrow(ResourceKey.create(Registries.CONFIGURED_FEATURE, TradeoffOres.id("ore_brasita"))).value();
		JsonObject json = ConfiguredFeature.DIRECT_CODEC
				.encodeStart(access.createSerializationContext(JsonOps.INSTANCE), feature).getOrThrow().getAsJsonObject();
		JsonObject config = json.getAsJsonObject("config");
		helper.assertTrue(config.get("size").getAsInt() == 3, "tamanho da veia esperado 3");
		JsonArray targets = config.getAsJsonArray("targets");
		helper.assertTrue(targets.size() == 2, "esperados 2 alvos, vieram " + targets.size());
		helper.assertTrue(hasTarget(targets, "minecraft:stone_ore_replaceables", "tradeoff_ores:brasita_ore"),
				"falta stone_ore_replaceables -> brasita_ore");
		helper.assertTrue(hasTarget(targets, "minecraft:deepslate_ore_replaceables", "tradeoff_ores:deepslate_brasita_ore"),
				"falta deepslate_ore_replaceables -> deepslate_brasita_ore");
		helper.succeed();
	}

	private static boolean hasTarget(JsonArray targets, String tag, String block) {
		for (JsonElement e : targets) {
			JsonObject t = e.getAsJsonObject();
			String targetTag = t.getAsJsonObject("target").get("tag").getAsString();
			String name = t.getAsJsonObject("state").get("Name").getAsString();
			if (targetTag.equals(tag) && name.equals(block)) {
				return true;
			}
		}
		return false;
	}

	private static boolean inBiome(GameTestHelper helper, OreType ore, ResourceKey<Biome> biome) {
		Biome b = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(biome).value();
		List<net.minecraft.core.HolderSet<PlacedFeature>> steps = b.getGenerationSettings().features();
		int step = GenerationStep.Decoration.UNDERGROUND_ORES.ordinal();
		if (step >= steps.size()) {
			return false;
		}
		return steps.get(step).stream().anyMatch(h -> h.is(ModOreFeatures.placedKey(ore)));
	}

	private static void inAndOut(GameTestHelper helper, OreType ore, List<ResourceKey<Biome>> in, List<ResourceKey<Biome>> out) {
		for (ResourceKey<Biome> biome : in) {
			helper.assertTrue(inBiome(helper, ore, biome), ore.id() + " deveria nascer em " + biome.identifier());
		}
		for (ResourceKey<Biome> biome : out) {
			helper.assertTrue(!inBiome(helper, ore, biome), ore.id() + " nao deveria nascer em " + biome.identifier());
		}
		helper.succeed();
	}

	// No servidor de gametest o Overworld e plano: foundInOverworld so pega planicie.
	@GameTest
	public void biomasDaCelerita(GameTestHelper helper) {
		inAndOut(helper, OreType.CELERITA, List.of(Biomes.PLAINS), List.of(Biomes.NETHER_WASTES, Biomes.THE_END));
	}

	@GameTest
	public void biomasDaBrasita(GameTestHelper helper) {
		inAndOut(helper, OreType.BRASITA, List.of(Biomes.PLAINS), List.of(Biomes.NETHER_WASTES, Biomes.THE_END));
	}

	@GameTest
	public void biomasDaVitalita(GameTestHelper helper) {
		inAndOut(helper, OreType.VITALITA, List.of(Biomes.LUSH_CAVES), List.of(Biomes.DESERT, Biomes.DRIPSTONE_CAVES));
	}

	@GameTest
	public void biomasDaPluminita(GameTestHelper helper) {
		inAndOut(helper, OreType.PLUMINITA, List.of(Biomes.DRIPSTONE_CAVES), List.of(Biomes.DESERT, Biomes.LUSH_CAVES));
	}

	@GameTest
	public void biomasDaZefirita(GameTestHelper helper) {
		inAndOut(helper, OreType.ZEFIRITA, List.of(Biomes.JAGGED_PEAKS, Biomes.FROZEN_PEAKS, Biomes.STONY_PEAKS),
				List.of(Biomes.DESERT, Biomes.PLAINS));
	}

	@GameTest
	public void biomasDaUmbrita(GameTestHelper helper) {
		inAndOut(helper, OreType.UMBRITA, List.of(Biomes.DEEP_DARK), List.of(Biomes.DESERT, Biomes.LUSH_CAVES));
	}
}
