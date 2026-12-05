package io.github.marcofilho1.tradeoffores.gametest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

/**
 * Raridade real dos minerios, com a geracao normal do Overworld.
 *
 * <p>{@link #levantamentoPequeno} roda sempre: seed fixa, poucos chunks, confere que cada minerio
 * so aparece na sua faixa de altura, que a busca de biomas acha os 4 biomas e que os chunks
 * gerados tem diamante (prova de que a etapa de minerios rodou).
 *
 * <p>{@link #levantamentoCompleto} so mede quando a variavel de ambiente {@code TRADEOFF_ORES_SURVEY=full}
 * existe (ou a propriedade {@code -Dtradeoff_ores.survey=full}). Ele escreve
 * {@code ore-survey-<seed>.csv} e o resumo {@code ore-survey.md} na pasta do servidor de teste
 * ({@code build/run/gameTest}). Comando (uma seed por servidor):
 * {@code ./gradlew runGameTest -PoreSurvey -PoreSurveySeeds=1 -PgametestFilter="tradeoff_ores_test:ore_survey_*"}.
 */
public class OreSurveyGameTest {
	/**
	 * Ambiente proprio (data/tradeoff_ores_test/test_environment/survey.json): os testes do
	 * levantamento rodam numa leva separada. Gerar muitos chunks ocupa os workers do servidor e
	 * atrasava a luz dos outros testes da mesma leva (enxadaCresceNoEscuro via luz 15).
	 */
	private static final String SURVEY_ENV = "tradeoff_ores_test:survey";
	private static final long SMALL_SEED = 20261205L;
	private static final long[] FULL_SEEDS = {20261205L, 1L, 424242L, -7380155L, 8675309L, 31415926L};
	private static final int FULL_SIDE = 128;
	private static final int FULL_PER_ORE_PER_SEED = 60;
	/** Folga para a esfera do minerio, que passa um pouco da altura sorteada. */
	private static final int Y_SLACK = 3;

	private static boolean fullRequested() {
		String env = System.getenv("TRADEOFF_ORES_SURVEY");
		String prop = System.getProperty("tradeoff_ores.survey");
		return "full".equals(env) || "full".equals(prop);
	}

	private static void assertInsideBand(GameTestHelper helper, ChunkPos pos, Map<OreType, OreSurvey.Count> counts) {
		for (OreType ore : OreType.values()) {
			OreSurvey.Count c = counts.get(ore);
			if (c.blocks() == 0) {
				continue;
			}
			OreSurvey.Band band = OreSurvey.BANDS.get(ore);
			helper.assertTrue(c.minY() >= band.minY() - Y_SLACK && c.maxY() <= band.maxY() + Y_SLACK,
					ore.id() + " fora da faixa em " + pos + ": Y " + c.minY() + ".." + c.maxY());
		}
	}

	@GameTest(maxTicks = 20, environment = SURVEY_ENV)
	public void levantamentoPequeno(GameTestHelper helper) {
		ServerLevel level = OreSurvey.createLevel(helper.getLevel().getServer(), SMALL_SEED);
		Map<OreType, List<ChunkPos>> valid = new EnumMap<>(OreType.class);
		for (OreType ore : OreType.values()) {
			valid.put(ore, OreSurvey.validChunks(level, ore, 64));
			if (valid.get(ore).isEmpty()) {
				helper.assertTrue(false, "seed fixa sem chunk valido para " + ore.id() + " (maior fracao "
						+ OreSurvey.maxFraction(level, ore, 64) + ")");
			}
		}
		// Um chunk de cada bioma e um bloco 3x3 de chunks comuns.
		Set<ChunkPos> chunks = new LinkedHashSet<>();
		for (OreType ore : List.of(OreType.VITALITA, OreType.PLUMINITA, OreType.ZEFIRITA, OreType.UMBRITA)) {
			chunks.add(OreSurvey.pick(valid.get(ore), 1, SMALL_SEED).getFirst());
		}
		for (int x = 0; x < 3; x++) {
			for (int z = 0; z < 3; z++) {
				chunks.add(new ChunkPos(x, z));
			}
		}
		int diamonds = 0;
		for (ChunkPos pos : chunks) {
			Map<OreType, OreSurvey.Count> counts = OreSurvey.count(level, pos);
			assertInsideBand(helper, pos, counts);
			diamonds += OreSurvey.diamonds(level, pos);
		}
		// Os minerios do mod sao raros demais para garantir um bloco em 13 chunks. O diamante do jogo
		// (cerca de 3,7 por chunk) prova que os chunks passaram pela etapa de minerios.
		helper.assertTrue(diamonds > 0, "nenhum diamante em " + chunks.size() + " chunks: a geracao nao rodou");
		OreSurvey.unloadIdle(level);
		helper.succeed();
	}

	/**
	 * Variantes do filtro de lava da Brasita: {minY, maxY, raio, alvo, nome}. A primeira e a geracao
	 * atual; as outras sao opcoes para a proposta de raridade.
	 */
	private static final Object[][] LAVA_VARIANTS = {
		{0, 64, 5, BlockTags.STONE_ORE_REPLACEABLES, "atual: pedra, Y 0..64, raio 5"},
		{-64, -1, 5, BlockTags.DEEPSLATE_ORE_REPLACEABLES, "deepslate, Y -64..-1, raio 5"},
		{0, 64, 8, BlockTags.STONE_ORE_REPLACEABLES, "pedra, Y 0..64, raio 8"},
		{-64, 64, 5, BlockTags.BASE_STONE_OVERWORLD, "pedra e deepslate, Y -64..64, raio 5"},
	};

	private static final int[] ATTEMPT_SIZES = {3, 4, 5, 6, 8};
	private static final int ATTEMPT_TRIALS = 400;

	/**
	 * Quantos blocos uma tentativa do minerio coloca, por tamanho, dentro de deepslate macica. Cada
	 * tentativa usa um sorteio com semente fixa (tamanho e numero da tentativa). So mede no modo
	 * completo; escreve ore-survey-attempt.csv.
	 */
	@GameTest(maxTicks = 20, environment = SURVEY_ENV)
	public void blocosPorTentativa(GameTestHelper helper) {
		if (!fullRequested()) {
			helper.succeed();
			return;
		}
		ServerLevel level = helper.getLevel();
		BlockState ore = ModBlocks.oreBlock(OreType.CELERITA).defaultBlockState();
		for (int x = 0; x <= 8; x++) {
			for (int y = 0; y <= 8; y++) {
				for (int z = 0; z <= 8; z++) {
					helper.setBlock(new BlockPos(x, y, z), Blocks.DEEPSLATE);
				}
			}
		}
		List<String> csv = new ArrayList<>();
		for (int size : ATTEMPT_SIZES) {
			OreConfiguration config = new OreConfiguration(
					new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ore, size, 0.0f);
			long total = 0;
			for (int i = 0; i < ATTEMPT_TRIALS; i++) {
				Feature.ORE.place(config, level, level.getChunkSource().getGenerator(),
						RandomSource.create(size * 100_000L + i), helper.absolutePos(new BlockPos(4, 4, 4)));
				for (int x = 0; x <= 8; x++) {
					for (int y = 0; y <= 8; y++) {
						for (int z = 0; z <= 8; z++) {
							BlockPos at = new BlockPos(x, y, z);
							if (helper.getBlockState(at).is(ore.getBlock())) {
								total++;
								helper.setBlock(at, Blocks.DEEPSLATE);
							}
						}
					}
				}
			}
			csv.add(String.format(Locale.ROOT, "#attempt,%d,%d,%d", size, ATTEMPT_TRIALS, total));
		}
		try {
			Files.write(Path.of("ore-survey-attempt.csv"), csv);
		} catch (IOException e) {
			throw new IllegalStateException(e);
		}
		helper.succeed();
	}

	private static long[] requestedSeeds() {
		String prop = System.getProperty("tradeoff_ores.survey.seeds");
		if (prop == null || prop.isBlank()) {
			return FULL_SEEDS;
		}
		return Arrays.stream(prop.split(",")).map(String::trim).mapToLong(Long::parseLong).toArray();
	}

	@GameTest(maxTicks = 20, environment = SURVEY_ENV)
	public void levantamentoCompleto(GameTestHelper helper) {
		if (!fullRequested()) {
			helper.succeed();
			return;
		}
		// O nivel extra nao solta os chunks (nao recebe tick de entidades), por isso cada seed pode
		// rodar num servidor separado: -PoreSurveySeeds=1. O resumo junta todos os CSV da pasta.
		for (long seed : requestedSeeds()) {
			surveySeed(helper, seed);
		}
		writeSummary();
		helper.succeed();
	}

	private static void surveySeed(GameTestHelper helper, long seed) {
		List<String> csv = new ArrayList<>();
		long start = System.nanoTime();
		ServerLevel level = OreSurvey.createLevel(helper.getLevel().getServer(), seed);
		Map<OreType, List<ChunkPos>> picked = new EnumMap<>(OreType.class);
		for (OreType ore : OreType.values()) {
			List<ChunkPos> valid = OreSurvey.validChunks(level, ore, FULL_SIDE);
			csv.add(String.format(Locale.ROOT, "#scan,%d,%s,%d,%d", seed, ore.id(), valid.size(), FULL_SIDE * FULL_SIDE));
			// A Zefirita tem poucos chunks validos por seed: mede todos ate 200.
			int cap = ore == OreType.ZEFIRITA ? 200 : FULL_PER_ORE_PER_SEED;
			picked.put(ore, OreSurvey.pick(valid, cap, seed ^ ore.ordinal()));
		}
		for (OreType ore : OreType.values()) {
			int done = 0;
			for (ChunkPos pos : picked.get(ore)) {
				if (++done % 10 == 0) {
					OreSurvey.unloadIdle(level);
				}
				Map<OreType, OreSurvey.Count> counts = OreSurvey.count(level, pos);
				assertInsideBand(helper, pos, counts);
				OreSurvey.Count c = counts.get(ore);
				double fraction = OreSurvey.biomeFraction(level, pos, OreSurvey.BANDS.get(ore));
				csv.add(String.format(Locale.ROOT, "%d,%s,%d,%d,%.3f,%d,%d", seed, ore.id(), pos.x(), pos.z(),
						fraction, c.blocks(), c.exposed()));
				if (ore == OreType.BRASITA) {
					for (int v = 0; v < LAVA_VARIANTS.length; v++) {
						Object[] lv = LAVA_VARIANTS[v];
						@SuppressWarnings("unchecked")
						TagKey<Block> tag = (TagKey<Block>) lv[3];
						csv.add(String.format(Locale.ROOT, "#lava,%d,%d,%d,%.4f,%d", seed, pos.x(), pos.z(),
								OreSurvey.nearLavaFraction(level, pos, 64, seed, (int) lv[0], (int) lv[1], tag, (int) lv[2]), v));
					}
				}
				if (ore == OreType.CELERITA) {
					csv.add(String.format(Locale.ROOT, "#diamond,%d,%d,%d,%d", seed, pos.x(), pos.z(),
							OreSurvey.diamonds(level, pos)));
				}
			}
			OreSurvey.unloadIdle(level);
			System.out.println("[ore-survey] seed " + seed + " " + ore.id() + " " + picked.get(ore).size()
					+ " chunks | " + OreSurvey.stats(level));
		}
		csv.add(String.format(Locale.ROOT, "#seconds,%d,%.0f", seed, (System.nanoTime() - start) / 1e9));
		try {
			Files.write(Path.of("ore-survey-" + seed + ".csv"), csv);
		} catch (IOException e) {
			throw new IllegalStateException(e);
		}
	}

	/** Junta todos os ore-survey-*.csv da pasta em ore-survey.md. */
	private static void writeSummary() {
		Map<OreType, List<double[]>> rows = new EnumMap<>(OreType.class);
		Map<OreType, long[]> scan = new EnumMap<>(OreType.class);
		List<String> seeds = new ArrayList<>();
		long[] diamond = new long[2];
		double[][] lava = new double[LAVA_VARIANTS.length][2];
		try (var files = Files.list(Path.of("."))) {
			for (Path file : files.filter(f -> f.getFileName().toString().matches("ore-survey--?\\d+\\.csv")).sorted().toList()) {
				for (String line : Files.readAllLines(file)) {
					String[] f = line.split(",");
					if (line.startsWith("#scan")) {
						long[] sc = scan.computeIfAbsent(OreType.valueOf(f[2].toUpperCase(Locale.ROOT)), o -> new long[2]);
						sc[0] += Long.parseLong(f[3]);
						sc[1] += Long.parseLong(f[4]);
						if (!seeds.contains(f[1])) {
							seeds.add(f[1]);
						}
					} else if (line.startsWith("#lava")) {
						int v = f.length > 5 ? Integer.parseInt(f[5]) : 0;
						lava[v][0] += Double.parseDouble(f[4]);
						lava[v][1]++;
					} else if (line.startsWith("#diamond")) {
						diamond[0] += Long.parseLong(f[4]);
						diamond[1]++;
					} else if (!line.startsWith("#")) {
						rows.computeIfAbsent(OreType.valueOf(f[1].toUpperCase(Locale.ROOT)), o -> new ArrayList<>())
								.add(new double[] {Double.parseDouble(f[4]), Double.parseDouble(f[5]), Double.parseDouble(f[6])});
					}
				}
			}
		} catch (IOException e) {
			throw new IllegalStateException(e);
		}
		StringBuilder md = new StringBuilder();
		md.append("# Levantamento de minerios\n\n");
		md.append(String.format(Locale.ROOT, "Seeds: %s. Area de busca por seed: %dx%d chunks em volta de (0, 0). "
				+ "Chunk valido: pelo menos %.0f%% das amostras da faixa no bioma.%n%n",
				String.join(", ", seeds), FULL_SIDE, FULL_SIDE, OreSurvey.VALID_FRACTION * 100));
		md.append("Celerita e Brasita: medidas em chunks de planicie (ver OreSurvey.BANDS).\n\n");
		md.append("| Minerio | Chunks medidos | Blocos/chunk (media) | Desvio | Chunks com 0 | Expostos "
				+ "| Fracao media do bioma | Blocos por chunk todo no bioma | Chunks validos na busca |\n");
		md.append("|---|---|---|---|---|---|---|---|---|\n");
		for (OreType ore : OreType.values()) {
			List<double[]> r = rows.getOrDefault(ore, List.of());
			double n = r.size();
			double sum = 0;
			double sumSq = 0;
			double exposed = 0;
			double fraction = 0;
			int zero = 0;
			for (double[] row : r) {
				fraction += row[0];
				sum += row[1];
				sumSq += row[1] * row[1];
				exposed += row[2];
				if (row[1] == 0) {
					zero++;
				}
			}
			double mean = n == 0 ? 0 : sum / n;
			double sd = n < 2 ? 0 : Math.sqrt(Math.max(0, (sumSq - n * mean * mean) / (n - 1)));
			long[] sc = scan.getOrDefault(ore, new long[] {0, 1});
			md.append(String.format(Locale.ROOT, "| %s | %d | %.2f | %.2f | %.0f%% | %.0f%% | %.2f | %.2f | %.2f%% |%n",
					ore.id(), r.size(), mean, sd, n == 0 ? 0 : 100.0 * zero / n, sum == 0 ? 0 : 100.0 * exposed / sum,
					n == 0 ? 0 : fraction / n, fraction == 0 ? 0 : sum / fraction, 100.0 * sc[0] / sc[1]));
		}
		md.append(String.format(Locale.ROOT, "%nReferencia do jogo: diamante (pedra e deepslate) = %.2f blocos/chunk "
				+ "em %d chunks comuns.%n", diamond[1] == 0 ? 0 : (double) diamond[0] / diamond[1], diamond[1]));
		md.append("\n| Filtro de lava da Brasita | Posicoes que passam |\n|---|---|\n");
		for (int v = 0; v < LAVA_VARIANTS.length; v++) {
			md.append(String.format(Locale.ROOT, "| %s | %.2f%% (%d chunks, 64 posicoes por chunk) |%n", LAVA_VARIANTS[v][4],
					lava[v][1] == 0 ? 0 : 100 * lava[v][0] / lava[v][1], (int) lava[v][1]));
		}
		Path attempts = Path.of("ore-survey-attempt.csv");
		if (Files.exists(attempts)) {
			md.append("\n| Tamanho da veia | Blocos por tentativa (em deepslate macica) |\n|---|---|\n");
			try {
				for (String line : Files.readAllLines(attempts)) {
					String[] f = line.split(",");
					md.append(String.format(Locale.ROOT, "| %s | %.3f |%n", f[1],
							Double.parseDouble(f[3]) / Double.parseDouble(f[2])));
				}
			} catch (IOException e) {
				throw new IllegalStateException(e);
			}
		}
		try {
			Files.writeString(Path.of("ore-survey.md"), md.toString());
		} catch (IOException e) {
			throw new IllegalStateException(e);
		}
		System.out.println("[ore-survey]\n" + md);
	}
}
