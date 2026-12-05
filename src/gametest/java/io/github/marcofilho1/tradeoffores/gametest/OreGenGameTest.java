package io.github.marcofilho1.tradeoffores.gametest;

import java.util.Optional;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.registry.ModBlocks;
import io.github.marcofilho1.tradeoffores.worldgen.NearFluidPlacement;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacementContext;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

public class OreGenGameTest {
	private static final BlockPos CENTER = new BlockPos(3, 3, 3);

	private static long positions(GameTestHelper helper, BlockPos at) {
		ServerLevel level = helper.getLevel();
		PlacementContext context = new PlacementContext(level, level.getChunkSource().getGenerator(), Optional.empty());
		NearFluidPlacement modifier = new NearFluidPlacement(FluidTags.LAVA, 5);
		return modifier.getPositions(context, level.getRandom(), helper.absolutePos(at)).count();
	}

	@GameTest
	public void nearFluidComLava(GameTestHelper helper) {
		helper.setBlock(CENTER.offset(3, 0, 0), Blocks.LAVA);
		helper.assertTrue(positions(helper, CENTER) == 1, "lava a 3 blocos deveria manter a posicao");
		helper.succeed();
	}

	@GameTest
	public void nearFluidSemLava(GameTestHelper helper) {
		helper.assertTrue(positions(helper, CENTER) == 0, "sem lava a posicao deveria sumir");
		helper.succeed();
	}

	@GameTest
	public void nearFluidIgnoraLavaForaDoRaio(GameTestHelper helper) {
		helper.setBlock(CENTER.offset(6, 0, 0), Blocks.LAVA);
		helper.assertTrue(positions(helper, CENTER) == 0, "lava a 6 blocos esta fora do raio 5");
		helper.succeed();
	}

	private static void featurePlacesOre(GameTestHelper helper, OreType ore, Block target) {
		for (int x = 0; x <= 6; x++) {
			for (int y = 0; y <= 6; y++) {
				for (int z = 0; z <= 6; z++) {
					helper.setBlock(new BlockPos(x, y, z), target);
				}
			}
		}
		ServerLevel level = helper.getLevel();
		ResourceKey<ConfiguredFeature<?, ?>> key = ResourceKey.create(Registries.CONFIGURED_FEATURE,
				TradeoffOres.id("ore_" + ore.id()));
		ConfiguredFeature<?, ?> feature = level.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE)
				.getOrThrow(key).value();
		// Com tamanho 3 a esfera e minuscula: uma tentativa sozinha pode nao tocar bloco nenhum.
		boolean placed = false;
		for (int attempt = 0; attempt < 50 && !placed; attempt++) {
			placed = feature.place(level, level.getChunkSource().getGenerator(), level.getRandom(),
					helper.absolutePos(CENTER));
		}
		helper.assertTrue(placed, "feature ore_" + ore.id() + " nao colocou nada em 50 tentativas");
		Block oreBlock = ModBlocks.oreBlock(ore);
		int found = 0;
		for (int x = 0; x <= 6; x++) {
			for (int y = 0; y <= 6; y++) {
				for (int z = 0; z <= 6; z++) {
					if (helper.getBlockState(new BlockPos(x, y, z)).is(oreBlock)) {
						found++;
					}
				}
			}
		}
		helper.assertTrue(found >= 1, "nenhum bloco de " + ore.id() + " apareceu");
		helper.succeed();
	}

	@GameTest
	public void featuresColocamMinerioCelerita(GameTestHelper helper) {
		featurePlacesOre(helper, OreType.CELERITA, Blocks.DEEPSLATE);
	}

	@GameTest
	public void featuresColocamMinerioBrasita(GameTestHelper helper) {
		helper.setBlock(CENTER.offset(4, 0, 0), Blocks.LAVA);
		featurePlacesOre(helper, OreType.BRASITA, Blocks.STONE);
	}

	@GameTest
	public void featuresColocamMinerioBrasitaDeDeepslate(GameTestHelper helper) {
		helper.setBlock(CENTER.offset(4, 0, 0), Blocks.LAVA);
		for (int x = 0; x <= 6; x++) {
			for (int y = 0; y <= 6; y++) {
				for (int z = 0; z <= 6; z++) {
					helper.setBlock(new BlockPos(x, y, z), Blocks.DEEPSLATE);
				}
			}
		}
		helper.setBlock(CENTER.offset(4, 0, 0), Blocks.LAVA);
		Block ore = BuiltInRegistries.BLOCK.getValue(TradeoffOres.id("deepslate_brasita_ore"));
		helper.assertTrue(ore != Blocks.AIR, "bloco deepslate_brasita_ore nao registrado");
		ServerLevel level = helper.getLevel();
		ConfiguredFeature<?, ?> feature = level.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE)
				.getOrThrow(ResourceKey.create(Registries.CONFIGURED_FEATURE, TradeoffOres.id("ore_brasita"))).value();
		boolean placed = false;
		for (int attempt = 0; attempt < 50 && !placed; attempt++) {
			placed = feature.place(level, level.getChunkSource().getGenerator(), level.getRandom(),
					helper.absolutePos(CENTER));
		}
		helper.assertTrue(placed, "feature ore_brasita nao colocou nada em deepslate");
		int found = 0;
		int stone = 0;
		for (int x = 0; x <= 6; x++) {
			for (int y = 0; y <= 6; y++) {
				for (int z = 0; z <= 6; z++) {
					var state = helper.getBlockState(new BlockPos(x, y, z));
					if (state.is(ore)) {
						found++;
					}
					if (state.is(ModBlocks.oreBlock(OreType.BRASITA))) {
						stone++;
					}
				}
			}
		}
		helper.assertTrue(found >= 1, "nenhum deepslate_brasita_ore apareceu");
		helper.assertTrue(stone == 0, "a deepslate nao deveria receber brasita_ore de pedra");
		helper.succeed();
	}

	@GameTest
	public void featuresColocamMinerioVitalita(GameTestHelper helper) {
		featurePlacesOre(helper, OreType.VITALITA, Blocks.STONE);
	}

	@GameTest
	public void featuresColocamMinerioPluminitaEmPedra(GameTestHelper helper) {
		featurePlacesOre(helper, OreType.PLUMINITA, Blocks.STONE);
	}

	@GameTest
	public void featuresColocamMinerioPluminitaEmDripstone(GameTestHelper helper) {
		featurePlacesOre(helper, OreType.PLUMINITA, Blocks.DRIPSTONE_BLOCK);
	}

	@GameTest
	public void featuresColocamMinerioZefiritaEmPedra(GameTestHelper helper) {
		featurePlacesOre(helper, OreType.ZEFIRITA, Blocks.STONE);
	}

	@GameTest
	public void featuresColocamMinerioZefiritaEmCalcite(GameTestHelper helper) {
		featurePlacesOre(helper, OreType.ZEFIRITA, Blocks.CALCITE);
	}

	@GameTest
	public void featuresColocamMinerioUmbrita(GameTestHelper helper) {
		featurePlacesOre(helper, OreType.UMBRITA, Blocks.DEEPSLATE);
	}
}
