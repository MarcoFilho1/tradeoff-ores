package io.github.marcofilho1.tradeoffores.gametest;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.effects.SetPerks;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.TagValueOutput;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

/** Beneficios de conjunto da Brasita, da Vitalita, da Pluminita, da Zefirita e da Umbrita. */
public class SetPerksGameTest {
	private static final double EPS = 1.0e-4;
	private static final Item[] IRON_SET =
			{Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS};
	private static final EquipmentSlot[] ARMOR_SLOTS =
			{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static final Identifier BRASITA_ID = Identifier.fromNamespaceAndPath("tradeoff_ores", "set/brasita_knockback");
	private static final Identifier PLUMINITA_ID = Identifier.fromNamespaceAndPath("tradeoff_ores", "set/pluminita_fall");

	private static ServerPlayer wearing(GameTestHelper helper, OreType ore) {
		ServerPlayer p = helper.makeMockServerPlayerInLevel();
		p.setGameMode(GameType.SURVIVAL);
		for (int i = 0; i < ARMOR_SLOTS.length; i++) {
			ItemStack stack = new ItemStack(IRON_SET[i]);
			if (ore != null) {
				stack.set(ModComponents.FUSION, new Fusion(ore));
			}
			p.setItemSlot(ARMOR_SLOTS[i], stack);
		}
		p.doTick();
		return p;
	}

	@GameTest
	public void brasitaResisteRecuo(GameTestHelper helper) {
		ServerPlayer p = wearing(helper, OreType.BRASITA);
		AttributeModifier mod = p.getAttribute(Attributes.KNOCKBACK_RESISTANCE).getModifier(BRASITA_ID);
		helper.assertTrue(mod != null && Math.abs(mod.amount() - 0.6) < EPS, "esperado +0,6 de resistencia a recuo");
		p.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
		p.doTick();
		helper.assertTrue(p.getAttribute(Attributes.KNOCKBACK_RESISTANCE).getModifier(BRASITA_ID) == null,
				"sem o conjunto o modificador devia sair");
		helper.succeed();
	}

	@GameTest
	public void vitalitaRegeneraAbaixoDeQuatroCoracoes(GameTestHelper helper) {
		ServerPlayer p = wearing(helper, OreType.VITALITA);
		p.setHealth(6.0f);
		SetPerks.vitalitaCheck(p, 1000);
		helper.assertTrue(p.hasEffect(MobEffects.REGENERATION), "devia ganhar Regeneracao");
		helper.assertTrue(p.getEffect(MobEffects.REGENERATION).getAmplifier() == 0, "Regeneracao I");
		p.removeEffect(MobEffects.REGENERATION);
		p.setHealth(6.0f);
		SetPerks.vitalitaCheck(p, 1100);
		helper.assertFalse(p.hasEffect(MobEffects.REGENERATION), "a recarga devia impedir um segundo efeito");
		SetPerks.vitalitaCheck(p, 3400);
		helper.assertTrue(p.hasEffect(MobEffects.REGENERATION), "depois da recarga devia regenerar de novo");
		helper.succeed();
	}

	@GameTest
	public void vitalitaNaoRegeneraComVidaAlta(GameTestHelper helper) {
		ServerPlayer p = wearing(helper, OreType.VITALITA);
		p.setHealth(10.0f);
		SetPerks.vitalitaCheck(p, 1000);
		helper.assertFalse(p.hasEffect(MobEffects.REGENERATION), "vida alta nao regenera");
		helper.succeed();
	}

	@GameTest
	public void vitalitaNaoGastaRecargaCriativoOuEspectador(GameTestHelper helper) {
		ServerPlayer p = wearing(helper, OreType.VITALITA);
		p.setHealth(6.0f);
		p.setGameMode(GameType.CREATIVE);
		SetPerks.vitalitaCheck(p, 1000);
		helper.assertFalse(p.hasEffect(MobEffects.REGENERATION), "criativo nao regenera");
		p.setGameMode(GameType.SPECTATOR);
		SetPerks.vitalitaCheck(p, 1000);
		helper.assertFalse(p.hasEffect(MobEffects.REGENERATION), "espectador nao regenera");
		p.setGameMode(GameType.SURVIVAL);
		p.setHealth(6.0f);
		SetPerks.vitalitaCheck(p, 1000);
		helper.assertTrue(p.hasEffect(MobEffects.REGENERATION), "a recarga nao devia ter sido gasta");
		helper.succeed();
	}

	@GameTest
	public void vitalitaNaoRegeneraMorto(GameTestHelper helper) {
		ServerPlayer p = wearing(helper, OreType.VITALITA);
		p.setHealth(0.0f);
		helper.assertTrue(p.isDeadOrDying(), "devia estar morto");
		SetPerks.vitalitaCheck(p, 1000);
		helper.assertFalse(p.hasEffect(MobEffects.REGENERATION), "morto nao ganha efeito");
		helper.succeed();
	}

	@GameTest
	public void pluminitaQuedaPelaMetade(GameTestHelper helper) {
		ServerPlayer p = wearing(helper, OreType.PLUMINITA);
		helper.assertTrue(Math.abs(p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER) - 0.5) < EPS,
				"esperado multiplicador 0,5 mas foi " + p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER));
		p.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
		p.doTick();
		helper.assertTrue(p.getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER).getModifier(PLUMINITA_ID) == null,
				"sem o conjunto o modificador devia sair");
		helper.succeed();
	}

	private static BlockState landOnFarmland(GameTestHelper helper, ServerPlayer p) {
		BlockPos rel = new BlockPos(1, 1, 1);
		BlockPos pos = helper.absolutePos(rel);
		helper.getLevel().setBlockAndUpdate(pos, Blocks.FARMLAND.defaultBlockState());
		BlockState state = helper.getLevel().getBlockState(pos);
		state.getBlock().fallOn(helper.getLevel(), state, pos, p, 3.0);
		return helper.getLevel().getBlockState(pos);
	}

	@GameTest
	public void pluminitaNaoPisoteiaTerraArada(GameTestHelper helper) {
		ServerPlayer p = wearing(helper, OreType.PLUMINITA);
		helper.assertTrue(landOnFarmland(helper, p).is(Blocks.FARMLAND), "a terra arada devia continuar");
		helper.succeed();
	}

	@GameTest
	public void semConjuntoPisoteia(GameTestHelper helper) {
		ServerPlayer p = wearing(helper, null);
		helper.assertTrue(landOnFarmland(helper, p).is(Blocks.DIRT), "sem o conjunto a terra arada vira terra");
		helper.succeed();
	}

	/** FoodData nao expoe a exaustao; ela aparece nos dados salvos. */
	private static float exhaustion(ServerPlayer p) {
		TagValueOutput out = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
		p.getFoodData().addAdditionalSaveData(out);
		return out.buildResult().getFloatOr("foodExhaustionLevel", -1.0f);
	}

	/** Corre 20 blocos no chao pelo mesmo metodo que o jogo chama a cada movimento; devolve a exaustao gasta. */
	private static float sprint20Blocks(ServerPlayer p) {
		p.setOnGround(true);
		p.setSprinting(true);
		float before = exhaustion(p);
		p.checkMovementStatistics(20.0, 0.0, 0.0);
		return exhaustion(p) - before;
	}

	@GameTest
	public void zefiritaCorrerNaoGastaFome(GameTestHelper helper) {
		ServerPlayer p = wearing(helper, OreType.ZEFIRITA);
		float spent = sprint20Blocks(p);
		helper.assertTrue(Math.abs(spent) < EPS, "correr com o conjunto nao devia gastar, gastou " + spent);
		float before = exhaustion(p);
		p.jumpFromGround();
		float jump = exhaustion(p) - before;
		helper.assertTrue(Math.abs(jump - 0.2) < EPS, "pular correndo devia gastar 0,2 mas gastou " + jump);
		helper.succeed();
	}

	@GameTest
	public void zefiritaSemConjuntoGasta(GameTestHelper helper) {
		ServerPlayer p = wearing(helper, null);
		float spent = sprint20Blocks(p);
		helper.assertTrue(Math.abs(spent - 2.0) < EPS, "correr 20 blocos devia gastar 2,0 mas gastou " + spent);
		helper.succeed();
	}

	private static final BlockPos SENSOR = new BlockPos(1, 1, 1);

	/** Poe o sensor de sculk depois de vestir (vestir tambem gera vibracao) e o jogador a 3 blocos dele. */
	private static ServerPlayer nearSensor(GameTestHelper helper, OreType ore) {
		ServerPlayer p = wearing(helper, ore);
		helper.setBlock(SENSOR, Blocks.SCULK_SENSOR);
		BlockPos start = helper.absolutePos(new BlockPos(1, 1, 4));
		p.snapTo(start.getX() + 0.5, start.getY(), start.getZ() + 0.5, 0.0f, 0.0f);
		return p;
	}

	/** Anda 5 blocos emitindo os passos como o jogo faz, e mais queda, nado e respingo. */
	private static void walk5Blocks(GameTestHelper helper, ServerPlayer p) {
		BlockState floor = Blocks.STONE.defaultBlockState();
		for (int i = 0; i < 5; i++) {
			p.snapTo(p.getX() + 1.0, p.getY(), p.getZ(), 0.0f, 0.0f);
			helper.getLevel().gameEvent(GameEvent.STEP, p.position(), GameEvent.Context.of(p, floor));
		}
		helper.getLevel().gameEvent(GameEvent.HIT_GROUND, p.position(), GameEvent.Context.of(p, floor));
		p.gameEvent(GameEvent.SWIM);
		p.gameEvent(GameEvent.SPLASH);
	}

	private static void assertSensorActive(GameTestHelper helper) {
		helper.assertBlockProperty(SENSOR, SculkSensorBlock.PHASE, SculkSensorPhase.ACTIVE);
	}

	@GameTest
	public void umbritaPassosNaoAtivamSensor(GameTestHelper helper) {
		ServerPlayer p = nearSensor(helper, OreType.UMBRITA);
		walk5Blocks(helper, p);
		helper.runAfterDelay(15, () -> {
			helper.assertBlockProperty(SENSOR, SculkSensorBlock.PHASE, SculkSensorPhase.INACTIVE);
			helper.assertBlockProperty(SENSOR, SculkSensorBlock.POWER, 0);
			helper.succeed();
		});
	}

	@GameTest
	public void umbritaBauAindaAtiva(GameTestHelper helper) {
		ServerPlayer p = nearSensor(helper, OreType.UMBRITA);
		BlockPos chest = new BlockPos(3, 1, 3);
		helper.setBlock(chest, Blocks.CHEST);
		ChestBlockEntity be = helper.getBlockEntity(chest, ChestBlockEntity.class);
		be.startOpen(p);
		helper.succeedWhen(() -> assertSensorActive(helper));
	}

	@GameTest
	public void semConjuntoPassosAtivam(GameTestHelper helper) {
		ServerPlayer p = nearSensor(helper, null);
		walk5Blocks(helper, p);
		helper.succeedWhen(() -> assertSensorActive(helper));
	}
}
