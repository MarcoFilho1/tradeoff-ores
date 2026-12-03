package io.github.marcofilho1.tradeoffores.gametest;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;

import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

/** Equipa itens fundidos num jogador de teste e deixa o tick real disparar o evento de equipamento. */
public class EquipmentEffectsGameTest {
	private static final double EPS = 1.0e-9;

	private static ItemStack fused(Item item) {
		ItemStack stack = new ItemStack(item);
		stack.set(ModComponents.FUSION, new Fusion(OreType.CELERITA));
		return stack;
	}

	private static ServerPlayer player(GameTestHelper helper) {
		return helper.makeMockServerPlayerInLevel();
	}

	/** Um tick do jogador: o jogo detecta a troca de equipamento e chama o evento. */
	private static void tick(ServerPlayer player) {
		player.doTick();
	}

	private static double value(ServerPlayer p, Holder<Attribute> a) {
		return p.getAttributeValue(a);
	}

	private static double base(ServerPlayer p, Holder<Attribute> a) {
		return p.getAttributeBaseValue(a);
	}

	private static long ourModifiers(ServerPlayer p, Holder<Attribute> a) {
		return p.getAttribute(a).getModifiers().stream()
				.filter(m -> m.id().getNamespace().equals("tradeoff_ores")).count();
	}

	private static void near(GameTestHelper helper, double actual, double expected, String what) {
		helper.assertTrue(Math.abs(actual - expected) < EPS, what + ": esperado " + expected + " mas foi " + actual);
	}

	@GameTest
	public void peitoralAplicaVelocidadeDeCavar(GameTestHelper helper) {
		ServerPlayer p = player(helper);
		double speed = base(p, Attributes.MOVEMENT_SPEED);
		p.setItemSlot(EquipmentSlot.CHEST, fused(Items.NETHERITE_CHESTPLATE));
		tick(p);
		near(helper, value(p, Attributes.BLOCK_BREAK_SPEED), 1.28, "block_break_speed");
		near(helper, value(p, Attributes.MOVEMENT_SPEED), speed * 0.93, "movement_speed");
		helper.succeed();
	}

	@GameTest
	public void tirarPecaRemoveModificadores(GameTestHelper helper) {
		ServerPlayer p = player(helper);
		double speed = base(p, Attributes.MOVEMENT_SPEED);
		p.setItemSlot(EquipmentSlot.CHEST, fused(Items.NETHERITE_CHESTPLATE));
		tick(p);
		p.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
		tick(p);
		near(helper, value(p, Attributes.BLOCK_BREAK_SPEED), 1.0, "block_break_speed");
		near(helper, value(p, Attributes.MOVEMENT_SPEED), speed, "movement_speed");
		helper.assertValueEqual(ourModifiers(p, Attributes.BLOCK_BREAK_SPEED), 0L, "modificadores restantes");
		helper.succeed();
	}

	@GameTest
	public void trocarDuasVezesNaoRepete(GameTestHelper helper) {
		ServerPlayer p = player(helper);
		p.setItemSlot(EquipmentSlot.CHEST, fused(Items.NETHERITE_CHESTPLATE));
		tick(p);
		double first = value(p, Attributes.BLOCK_BREAK_SPEED);
		p.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
		tick(p);
		p.setItemSlot(EquipmentSlot.CHEST, fused(Items.NETHERITE_CHESTPLATE));
		tick(p);
		near(helper, value(p, Attributes.BLOCK_BREAK_SPEED), first, "block_break_speed");
		helper.assertValueEqual(ourModifiers(p, Attributes.BLOCK_BREAK_SPEED), 1L, "modificadores");
		helper.succeed();
	}

	@GameTest
	public void ferramentaNaMaoSecundariaNaoVale(GameTestHelper helper) {
		ServerPlayer p = player(helper);
		double speed = value(p, Attributes.ATTACK_SPEED);
		p.setItemSlot(EquipmentSlot.OFFHAND, fused(Items.NETHERITE_SWORD));
		tick(p);
		near(helper, value(p, Attributes.ATTACK_SPEED), speed, "attack_speed");
		helper.succeed();
	}

	@GameTest
	public void espadaNaMaoPrincipal(GameTestHelper helper) {
		ServerPlayer p = player(helper);
		// A espada de netherite comum ja muda a velocidade e o dano; o efeito da Celerita vem em cima.
		p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_SWORD));
		tick(p);
		double speed = value(p, Attributes.ATTACK_SPEED);
		double damage = value(p, Attributes.ATTACK_DAMAGE);
		p.setItemSlot(EquipmentSlot.MAINHAND, fused(Items.NETHERITE_SWORD));
		tick(p);
		near(helper, value(p, Attributes.ATTACK_SPEED), speed * 1.20, "attack_speed");
		near(helper, value(p, Attributes.ATTACK_DAMAGE), damage - 1.0, "attack_damage");
		helper.succeed();
	}

	/** Passo 5 do plano: renascer nao deixa modificador repetido nem sobrando. */
	@GameTest
	public void renascerNaoDeixaModificadorSobrando(GameTestHelper helper) {
		ServerPlayer p = player(helper);
		p.setItemSlot(EquipmentSlot.CHEST, fused(Items.NETHERITE_CHESTPLATE));
		tick(p);
		ServerPlayer reborn = helper.getLevel().getServer().getPlayerList()
				.respawn(p, true, Entity.RemovalReason.KILLED);
		tick(reborn);
		near(helper, value(reborn, Attributes.BLOCK_BREAK_SPEED), 1.28, "apos renascer com a peca");
		helper.assertValueEqual(ourModifiers(reborn, Attributes.BLOCK_BREAK_SPEED), 1L, "modificadores apos renascer");
		reborn.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
		tick(reborn);
		near(helper, value(reborn, Attributes.BLOCK_BREAK_SPEED), 1.0, "sem a peca");
		helper.assertValueEqual(ourModifiers(reborn, Attributes.BLOCK_BREAK_SPEED), 0L, "sem modificadores");
		helper.succeed();
	}
}
