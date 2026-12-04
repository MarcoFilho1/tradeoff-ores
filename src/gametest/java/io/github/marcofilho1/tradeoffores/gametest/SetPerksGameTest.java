package io.github.marcofilho1.tradeoffores.gametest;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.effects.SetPerks;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

/** Beneficios de conjunto da Brasita, da Vitalita e da Pluminita. */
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
}
