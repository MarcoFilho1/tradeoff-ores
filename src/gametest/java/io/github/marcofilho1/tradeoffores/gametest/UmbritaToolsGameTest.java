package io.github.marcofilho1.tradeoffores.gametest;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;
import io.github.marcofilho1.tradeoffores.tools.UmbritaToolBehaviors;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

/** Comportamentos das ferramentas fundidas com Umbrita: picareta silenciosa, machado, espada e enxada. */
public class UmbritaToolsGameTest {
	private static ItemStack fused(Item item) {
		ItemStack stack = new ItemStack(item);
		stack.set(ModComponents.FUSION, new Fusion(OreType.UMBRITA));
		return stack;
	}

	/** Jogador em modo sobrevivencia com a ferramenta na mao; os ticks aplicam os atributos e carregam o golpe. */
	private static ServerPlayer player(GameTestHelper helper, ItemStack tool, Vec3 rel, float yRot) {
		ServerPlayer p = helper.makeMockServerPlayerInLevel();
		p.setGameMode(GameType.SURVIVAL);
		p.setItemSlot(EquipmentSlot.MAINHAND, tool);
		for (int i = 0; i < 25; i++) p.doTick();
		Vec3 a = helper.absoluteVec(rel);
		p.snapTo(a.x, a.y, a.z, yRot, 0.0f);
		return p;
	}

	private static final BlockPos SENSOR = new BlockPos(1, 1, 1);
	private static final BlockPos GLASS = new BlockPos(1, 1, 4);

	/**
	 * Quebra um vidro (nao solta item, entao nenhum outro evento chega ao sensor) a 3 blocos de um sensor
	 * de sculk posto depois de equipar (equipar tambem gera vibracao).
	 */
	private static void breakGlassNearSensor(GameTestHelper helper, ItemStack pickaxe) {
		helper.setBlock(GLASS, Blocks.GLASS);
		ServerPlayer p = player(helper, pickaxe, new Vec3(1.5, 1, 5.5), 180.0f);
		helper.setBlock(SENSOR, Blocks.SCULK_SENSOR);
		helper.assertTrue(p.gameMode.destroyBlock(helper.absolutePos(GLASS)), "o vidro devia quebrar");
		helper.assertBlockPresent(Blocks.AIR, GLASS);
	}

	@GameTest
	public void picaretaNetheriteNaoAtivaSensor(GameTestHelper helper) {
		breakGlassNearSensor(helper, fused(Items.NETHERITE_PICKAXE));
		helper.runAfterDelay(15, () -> {
			helper.assertBlockProperty(SENSOR, SculkSensorBlock.PHASE, SculkSensorPhase.INACTIVE);
			helper.assertBlockProperty(SENSOR, SculkSensorBlock.POWER, 0);
			helper.succeed();
		});
	}

	@GameTest
	public void picaretaComumAtivaSensor(GameTestHelper helper) {
		breakGlassNearSensor(helper, new ItemStack(Items.NETHERITE_PICKAXE));
		helper.succeedWhen(() -> helper.assertBlockProperty(SENSOR, SculkSensorBlock.PHASE, SculkSensorPhase.ACTIVE));
	}

	/** Ferro: chance 0,5. O sorteio troca so durante a quebra (tudo no mesmo tique do servidor). */
	private static void breakWithRoll(GameTestHelper helper, double roll) {
		UmbritaToolBehaviors.setRandomForTesting(() -> roll);
		try {
			breakGlassNearSensor(helper, fused(Items.IRON_PICKAXE));
		} finally {
			UmbritaToolBehaviors.setRandomForTesting(null);
		}
	}

	@GameTest
	public void picaretaFerroSorteioAltoAtivaSensor(GameTestHelper helper) {
		breakWithRoll(helper, 0.6);
		helper.succeedWhen(() -> helper.assertBlockProperty(SENSOR, SculkSensorBlock.PHASE, SculkSensorPhase.ACTIVE));
	}

	@GameTest
	public void picaretaFerroSorteioBaixoNaoAtivaSensor(GameTestHelper helper) {
		breakWithRoll(helper, 0.4);
		helper.runAfterDelay(15, () -> {
			helper.assertBlockProperty(SENSOR, SculkSensorBlock.PHASE, SculkSensorPhase.INACTIVE);
			helper.succeed();
		});
	}

	@GameTest
	public void paNetheriteNaoAtivaSensor(GameTestHelper helper) {
		helper.setBlock(GLASS, Blocks.DIRT);
		ServerPlayer p = player(helper, fused(Items.NETHERITE_SHOVEL), new Vec3(1.5, 1, 5.5), 180.0f);
		p.setGameMode(GameType.CREATIVE); // sem item solto: so o BLOCK_DESTROY poderia chegar ao sensor
		helper.setBlock(SENSOR, Blocks.SCULK_SENSOR);
		p.gameMode.destroyBlock(helper.absolutePos(GLASS));
		helper.assertBlockPresent(Blocks.AIR, GLASS);
		helper.runAfterDelay(15, () -> {
			helper.assertBlockProperty(SENSOR, SculkSensorBlock.PHASE, SculkSensorPhase.INACTIVE);
			helper.succeed();
		});
	}

	/** Golpe do jogador (no chao, olhando para +z) num zumbi parado que olha para {@code zombieYRot}. */
	private static Zombie hit(GameTestHelper helper, ItemStack weapon, int x, float zombieYRot) {
		ServerPlayer p = player(helper, weapon, new Vec3(x + 0.5, 1, 1.5), 0.0f);
		p.setOnGround(true);
		Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(x + 0.5, 1, 2.5));
		zombie.setYRot(zombieYRot);
		zombie.setYHeadRot(zombieYRot);
		zombie.setYBodyRot(zombieYRot);
		p.attack(zombie);
		return zombie;
	}

	private static float damage(Zombie zombie) {
		return zombie.getMaxHealth() - zombie.getHealth();
	}

	/** yRot 0 olha para +z (de costas para o jogador); 180 olha para -z (de frente). */
	private static final float AWAY = 0.0f;
	private static final float FACING = 180.0f;

	@GameTest
	public void machadoCega(GameTestHelper helper) {
		Zombie umbrita = hit(helper, fused(Items.NETHERITE_AXE), 1, FACING);
		MobEffectInstance blind = umbrita.getEffect(MobEffects.BLINDNESS);
		helper.assertTrue(blind != null, "o golpe do machado da Umbrita devia cegar");
		helper.assertTrue(blind.getDuration() == 40, "cegueira devia durar 40 ticks, durou " + blind.getDuration());

		Zombie plain = hit(helper, new ItemStack(Items.NETHERITE_AXE), 4, FACING);
		helper.assertTrue(!plain.hasEffect(MobEffects.BLINDNESS), "o machado comum nao devia cegar");
		helper.succeed();
	}

	@GameTest
	public void espadaPelasCostas(GameTestHelper helper) {
		float plain = damage(hit(helper, new ItemStack(Items.NETHERITE_SWORD), 1, AWAY));
		float umbrita = damage(hit(helper, fused(Items.NETHERITE_SWORD), 4, AWAY));
		helper.assertTrue(plain > 0.0f, "o golpe comum devia causar dano");
		helper.assertTrue(Math.abs(umbrita - 2.0f * plain) < 0.01f,
				"pelas costas, a espada netherite devia causar 2 x " + plain + ", causou " + umbrita);
		helper.succeed();
	}

	@GameTest
	public void espadaDeFrente(GameTestHelper helper) {
		float plain = damage(hit(helper, new ItemStack(Items.NETHERITE_SWORD), 1, FACING));
		float umbrita = damage(hit(helper, fused(Items.NETHERITE_SWORD), 4, FACING));
		helper.assertTrue(Math.abs(umbrita - 0.75f * plain) < 0.01f,
				"de frente, a espada devia causar 0,75 x " + plain + ", causou " + umbrita);
		helper.succeed();
	}

	/** Golpe durante o giro do tridente com Correnteza: o dano do giro (8) passa por {@code Player.attack}. */
	private static float spinDamage(GameTestHelper helper, ItemStack sword, int x) {
		ServerPlayer p = player(helper, sword, new Vec3(x + 0.5, 1, 1.5), 0.0f);
		p.setOnGround(true);
		p.startAutoSpinAttack(20, 8.0f, new ItemStack(Items.TRIDENT));
		Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(x + 0.5, 1, 2.5));
		zombie.setYRot(AWAY);
		zombie.setYHeadRot(AWAY);
		zombie.setYBodyRot(AWAY);
		p.attack(zombie);
		return damage(zombie);
	}

	@GameTest
	public void giroDoTridenteSemMultiplicador(GameTestHelper helper) {
		float plain = spinDamage(helper, new ItemStack(Items.NETHERITE_SWORD), 1);
		float umbrita = spinDamage(helper, fused(Items.NETHERITE_SWORD), 4);
		helper.assertTrue(plain > 0.0f, "o giro devia causar dano");
		helper.assertTrue(Math.abs(umbrita - plain) < 0.01f,
				"no giro do tridente a espada nao devia multiplicar: " + plain + " vs " + umbrita);
		helper.succeed();
	}

	private static final BlockPos WHEAT = new BlockPos(2, 2, 2);
	private static final int FORCED_TICKS = 200;

	/** Forca tiques aleatorios no trigo e devolve a idade final. */
	private static int forceRandomTicks(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos abs = helper.absolutePos(WHEAT);
		for (int i = 0; i < FORCED_TICKS; i++) {
			BlockState state = level.getBlockState(abs);
			state.randomTick(level, abs, level.getRandom());
		}
		BlockState state = level.getBlockState(abs);
		helper.assertTrue(state.is(Blocks.WHEAT), "o trigo devia continuar no lugar, virou " + state);
		return state.getValue(CropBlock.AGE);
	}

	/**
	 * Trigo numa caixa de pedra fechada (luz 0). O jogador fica dentro da caixa, a 1 bloco. Com a enxada
	 * comum o trigo nao cresce em {@value #FORCED_TICKS} tiques forcados; com a enxada da Umbrita cresce
	 * (a chance de nenhum crescimento em 200 tiques fica perto de 1e-7).
	 */
	@GameTest(maxTicks = 60)
	public void enxadaCresceNoEscuro(GameTestHelper helper) {
		for (int x = 0; x <= 4; x++) {
			for (int z = 0; z <= 4; z++) {
				helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
				helper.setBlock(new BlockPos(x, 5, z), Blocks.STONE);
				for (int y = 2; y <= 4; y++) {
					boolean wall = x == 0 || x == 4 || z == 0 || z == 4;
					helper.setBlock(new BlockPos(x, y, z), wall ? Blocks.STONE : Blocks.AIR);
				}
			}
		}
		helper.setBlock(WHEAT.below(), Blocks.FARMLAND);
		helper.setBlock(WHEAT, Blocks.WHEAT);
		ServerPlayer p = player(helper, new ItemStack(Items.NETHERITE_HOE), new Vec3(3.5, 2, 2.5), 0.0f);
		// Espera a luz da caixa fechada se propagar.
		helper.runAfterDelay(10, () -> {
			int light = helper.getLevel().getRawBrightness(helper.absolutePos(WHEAT), 0);
			helper.assertTrue(light < 9, "o trigo devia estar no escuro, luz " + light);
			int plainAge = forceRandomTicks(helper);
			helper.assertTrue(plainAge == 0, "com a enxada comum o trigo nao devia crescer, idade " + plainAge);

			p.setItemSlot(EquipmentSlot.MAINHAND, fused(Items.NETHERITE_HOE));
			p.doTick();
			int umbritaAge = forceRandomTicks(helper);
			helper.assertTrue(umbritaAge > 0, "com a enxada da Umbrita o trigo devia crescer no escuro");
			helper.succeed();
		});
	}
}
