package io.github.marcofilho1.tradeoffores.gametest;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.Executor;

import com.google.common.collect.ImmutableList;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.DerivedLevelData;
import net.minecraft.world.level.storage.LevelStorageSource;

/**
 * Mede quantos blocos de cada minerio a geracao real coloca por chunk.
 *
 * <p>O servidor de gametest usa um mundo plano. Esta classe cria, ao lado dele, um nivel extra com o
 * gerador normal do Overworld e uma seed escolhida. O nivel nao entra na lista do servidor e nao
 * recebe tick: so serve para gerar chunks e contar blocos.
 */
public final class OreSurvey {
	private OreSurvey() {}

	/** Onde cada minerio nasce. Copia da geracao (placed_feature e ModOreFeatures.biomes). */
	public record Band(int minY, int maxY, Set<ResourceKey<Biome>> biomes) {
		public boolean everywhere() {
			return biomes.isEmpty();
		}

		public int height() {
			return maxY - minY + 1;
		}
	}

	public static final Map<OreType, Band> BANDS = new EnumMap<>(OreType.class);

	// Celerita e Brasita usam BiomeSelectors.foundInOverworld(), que so pega os biomas que o
	// Overworld do servidor pode gerar. No servidor de gametest o Overworld e plano (so planicie),
	// entao, no nivel extra, esses dois minerios so nascem em planicie. O levantamento mede os dois
	// em chunks de planicie; num mundo normal eles nascem em todo o Overworld com a mesma densidade.
	static {
		BANDS.put(OreType.CELERITA, new Band(-64, 0, Set.of(Biomes.PLAINS)));
		BANDS.put(OreType.BRASITA, new Band(-64, 64, Set.of(Biomes.PLAINS)));
		BANDS.put(OreType.VITALITA, new Band(-64, 64, Set.of(Biomes.LUSH_CAVES)));
		BANDS.put(OreType.PLUMINITA, new Band(-64, 64, Set.of(Biomes.DRIPSTONE_CAVES)));
		BANDS.put(OreType.ZEFIRITA, new Band(100, 256, Set.of(Biomes.JAGGED_PEAKS, Biomes.FROZEN_PEAKS, Biomes.STONY_PEAKS)));
		BANDS.put(OreType.UMBRITA, new Band(-64, -20, Set.of(Biomes.DEEP_DARK)));
	}

	/** Um chunk e valido para o minerio se pelo menos esta fracao da faixa de altura e do bioma dele. */
	public static final double VALID_FRACTION = 0.25;

	/**
	 * Contagem de um minerio em um chunk: todos os blocos, os blocos com uma face no ar ou em fluido, e
	 * a menor e a maior altura em que ele apareceu (sem blocos: minY > maxY).
	 */
	public record Count(int blocks, int exposed, int minY, int maxY) {}

	// Seed do nivel que esta sendo construido. O construtor de ServerLevel le getSeed() antes de
	// a subclasse terminar, por isso o valor fica num campo estatico.
	private static long pendingSeed;

	private static final class SurveyLevel extends ServerLevel {
		private final long seed;

		SurveyLevel(MinecraftServer server, Executor executor, LevelStorageSource.LevelStorageAccess storage,
				ResourceKey<Level> key, LevelStem stem, long seed) {
			super(server, executor, storage, new DerivedLevelData(server.getWorldData(), server.getWorldData().overworldData()),
					key, stem, false, BiomeManager.obfuscateSeed(seed), ImmutableList.of(), false);
			this.seed = seed;
		}

		@Override
		public long getSeed() {
			// Durante o construtor da classe mae, "seed" ainda vale 0.
			return seed != 0 ? seed : pendingSeed;
		}
	}

	private static Object field(Object owner, String name) {
		try {
			Field f = MinecraftServer.class.getDeclaredField(name);
			f.setAccessible(true);
			return f.get(owner);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("campo " + name + " do MinecraftServer", e);
		}
	}

	/** Cria um Overworld normal com a seed dada. Chamar na thread do servidor. */
	public static synchronized ServerLevel createLevel(MinecraftServer server, long seed) {
		LevelStem stem = server.registryAccess().lookupOrThrow(Registries.WORLD_PRESET)
				.getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions()
				.get(LevelStem.OVERWORLD).orElseThrow();
		ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION,
				TradeoffOres.id("survey_" + Long.toUnsignedString(seed)));
		pendingSeed = seed;
		LevelStorageSource.LevelStorageAccess storage = (LevelStorageSource.LevelStorageAccess) field(server, "storageSource");
		deleteSavedChunks(storage.getDimensionPath(key));
		return new SurveyLevel(server, (Executor) field(server, "executor"), storage, key, stem, seed);
	}

	/**
	 * O servidor salva os chunks do nivel extra ao parar. Sem apagar a pasta, uma segunda rodada com a
	 * mesma seed leria chunks gerados com a geracao antiga e o levantamento mediria dados velhos.
	 */
	private static void deleteSavedChunks(Path dimensionDir) {
		if (!Files.exists(dimensionDir)) {
			return;
		}
		try (var paths = Files.walk(dimensionDir)) {
			for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
				Files.delete(path);
			}
		} catch (IOException e) {
			throw new IllegalStateException("nao apagou " + dimensionDir, e);
		}
	}

	/** Fracao das amostras de bioma do chunk, dentro da faixa do minerio, que sao do bioma dele. */
	public static double biomeFraction(ServerLevel level, ChunkPos chunk, Band band) {
		if (band.everywhere()) {
			return 1.0;
		}
		int minY = Math.max(band.minY(), level.getMinY());
		int maxY = Math.min(band.maxY(), level.getMaxY());
		int hits = 0;
		int total = 0;
		for (int dx : new int[] {1, 3}) {
			for (int dz : new int[] {1, 3}) {
				for (int y = minY; y <= maxY; y += 8) {
					Holder<Biome> biome = level.getUncachedNoiseBiome(chunk.x() * 4 + dx, y >> 2, chunk.z() * 4 + dz);
					total++;
					if (band.biomes().stream().anyMatch(biome::is)) {
						hits++;
					}
				}
			}
		}
		return total == 0 ? 0.0 : (double) hits / total;
	}

	/** Chunks validos para o minerio num quadrado de lado {@code side} chunks em volta de (0, 0). */
	public static List<ChunkPos> validChunks(ServerLevel level, OreType ore, int side) {
		Band band = BANDS.get(ore);
		List<ChunkPos> out = new ArrayList<>();
		int half = side / 2;
		for (int x = -half; x < side - half; x++) {
			for (int z = -half; z < side - half; z++) {
				ChunkPos pos = new ChunkPos(x, z);
				if (biomeFraction(level, pos, band) >= VALID_FRACTION) {
					out.add(pos);
				}
			}
		}
		return out;
	}

	/** Escolhe ate {@code max} chunks da lista, sempre os mesmos para a mesma seed. */
	public static List<ChunkPos> pick(List<ChunkPos> chunks, int max, long seed) {
		List<ChunkPos> copy = new ArrayList<>(chunks);
		Collections.shuffle(copy, new Random(seed));
		return copy.subList(0, Math.min(max, copy.size()));
	}

	private static boolean open(BlockState state) {
		return state.isAir() || !state.getFluidState().isEmpty();
	}

	private static BlockState neighbor(ServerLevel level, ChunkAccess home, BlockPos pos) {
		ChunkAccess chunk = home;
		int cx = pos.getX() >> 4;
		int cz = pos.getZ() >> 4;
		if (cx != home.getPos().x() || cz != home.getPos().z()) {
			chunk = level.getChunk(cx, cz, ChunkStatus.FEATURES, true);
		}
		return chunk.getBlockState(pos);
	}

	/** Gera o chunk ate o fim e conta os blocos de cada minerio nele. */
	public static Map<OreType, Count> count(ServerLevel level, ChunkPos pos) {
		ChunkAccess chunk = level.getChunk(pos.x(), pos.z(), ChunkStatus.FULL, true);
		// A Brasita tem dois blocos (pedra e deepslate); os dois contam como Brasita.
		Map<OreType, List<Block>> blocks = new EnumMap<>(OreType.class);
		for (OreType ore : OreType.values()) {
			blocks.put(ore, ore == OreType.BRASITA
					? List.of(ModBlocks.oreBlock(ore), ModBlocks.deepslateBrasitaOre())
					: List.of(ModBlocks.oreBlock(ore)));
		}
		List<Block> allOres = ModBlocks.allOreBlocks();
		int[] total = new int[OreType.values().length];
		int[] exposed = new int[OreType.values().length];
		int[] lowest = new int[OreType.values().length];
		int[] highest = new int[OreType.values().length];
		Arrays.fill(lowest, Integer.MAX_VALUE);
		Arrays.fill(highest, Integer.MIN_VALUE);
		LevelChunkSection[] sections = chunk.getSections();
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int i = 0; i < sections.length; i++) {
			LevelChunkSection section = sections[i];
			if (section.hasOnlyAir() || !section.maybeHas(s -> allOres.contains(s.getBlock()))) {
				continue;
			}
			int baseY = chunk.getSectionYFromSectionIndex(i) << 4;
			for (int x = 0; x < 16; x++) {
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						Block block = section.getBlockState(x, y, z).getBlock();
						for (OreType ore : OreType.values()) {
							if (!blocks.get(ore).contains(block)) {
								continue;
							}
							total[ore.ordinal()]++;
							int wx = pos.getMinBlockX() + x;
							int wy = baseY + y;
							lowest[ore.ordinal()] = Math.min(lowest[ore.ordinal()], wy);
							highest[ore.ordinal()] = Math.max(highest[ore.ordinal()], wy);
							int wz = pos.getMinBlockZ() + z;
							boolean isOpen = false;
							for (Direction d : Direction.values()) {
								cursor.set(wx + d.getStepX(), wy + d.getStepY(), wz + d.getStepZ());
								if (open(neighbor(level, chunk, cursor))) {
									isOpen = true;
									break;
								}
							}
							if (isOpen) {
								exposed[ore.ordinal()]++;
							}
						}
					}
				}
			}
		}
		Map<OreType, Count> out = new EnumMap<>(OreType.class);
		for (OreType ore : OreType.values()) {
			out.put(ore, new Count(total[ore.ordinal()], exposed[ore.ordinal()],
					lowest[ore.ordinal()], highest[ore.ordinal()]));
		}
		return out;
	}

	/**
	 * Referencia do jogo: blocos de minerio de diamante (pedra e deepslate) no chunk ja gerado. A
	 * wiki do jogo da cerca de 3,7 por chunk; serve para conferir que a contagem funciona.
	 */
	public static int diamonds(ServerLevel level, ChunkPos pos) {
		ChunkAccess chunk = level.getChunk(pos.x(), pos.z(), ChunkStatus.FULL, true);
		int n = 0;
		for (LevelChunkSection section : chunk.getSections()) {
			if (section.hasOnlyAir() || !section.maybeHas(OreSurvey::isDiamond)) {
				continue;
			}
			for (int x = 0; x < 16; x++) {
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						if (isDiamond(section.getBlockState(x, y, z))) {
							n++;
						}
					}
				}
			}
		}
		return n;
	}

	private static boolean isDiamond(BlockState state) {
		return state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE);
	}

	/**
	 * Fracao de posicoes sorteadas (semente fixa) entre {@code minY} e {@code maxY}, num bloco da tag
	 * {@code target}, com lava num cubo de raio {@code radius} em volta: a regra do near_fluid. Com
	 * Y 0..64, pedra e raio 5, e a chance de uma tentativa da Brasita passar do filtro de lava.
	 */
	public static double nearLavaFraction(ServerLevel level, ChunkPos pos, int samples, long seed, int minY, int maxY,
			TagKey<Block> target, int radius) {
		ChunkAccess home = level.getChunk(pos.x(), pos.z(), ChunkStatus.FULL, true);
		Random random = new Random(seed ^ ChunkPos.pack(pos.x(), pos.z()));
		BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		int hits = 0;
		for (int i = 0; i < samples; i++) {
			at.set(pos.getMinBlockX() + random.nextInt(16), minY + random.nextInt(maxY - minY + 1),
					pos.getMinBlockZ() + random.nextInt(16));
			if (!home.getBlockState(at).is(target)) {
				continue;
			}
			search:
			for (int dx = -radius; dx <= radius; dx++) {
				for (int dy = -radius; dy <= radius; dy++) {
					for (int dz = -radius; dz <= radius; dz++) {
						cursor.set(at.getX() + dx, at.getY() + dy, at.getZ() + dz);
						if (neighbor(level, home, cursor).getFluidState().is(FluidTags.LAVA)) {
							hits++;
							break search;
						}
					}
				}
			}
		}
		return (double) hits / samples;
	}

	/** Maior fracao de bioma achada no quadrado (para mensagens de erro). */
	public static double maxFraction(ServerLevel level, OreType ore, int side) {
		Band band = BANDS.get(ore);
		double best = 0;
		int half = side / 2;
		for (int x = -half; x < side - half; x++) {
			for (int z = -half; z < side - half; z++) {
				best = Math.max(best, biomeFraction(level, new ChunkPos(x, z), band));
			}
		}
		return best;
	}

	/**
	 * Solta os chunks que nao tem mais ticket, para a memoria nao crescer sem limite. O nivel nao
	 * recebe tick do servidor, por isso os tiques da fila de chunks rodam aqui.
	 */
	public static void unloadIdle(ServerLevel level) {
		for (int i = 0; i < 20; i++) {
			level.getChunkSource().tick(() -> true, false);
		}
		level.getChunkSource().getLightEngine().tryScheduleUpdate();
	}

	/** Chunks carregados no nivel e memoria usada, para o log. */
	public static String stats(ServerLevel level) {
		Runtime rt = Runtime.getRuntime();
		long usedMb = (rt.totalMemory() - rt.freeMemory()) >> 20;
		return level.gatherChunkSourceStats() + " | heap " + usedMb + "/" + (rt.maxMemory() >> 20) + " MB";
	}
}
