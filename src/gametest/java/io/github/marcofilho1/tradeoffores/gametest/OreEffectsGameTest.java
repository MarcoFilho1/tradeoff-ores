package io.github.marcofilho1.tradeoffores.gametest;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.effects.EquipmentEffects;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

/** Efeitos de armadura dos minerios do Plano 2 e troca de equipamento sem perder vida. */
public class OreEffectsGameTest {
	private static final double EPS = 1.0e-4;
	private static final Identifier VITALITA_HEALTH_ID =
			Identifier.fromNamespaceAndPath("tradeoff_ores", "armor/max_health/add_value");
	private static final Item[] NETHERITE_SET =
			{Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS};
	private static final Item[] IRON_SET =
			{Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS};
	private static final EquipmentSlot[] ARMOR_SLOTS =
			{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	private static ItemStack fused(Item item, OreType ore) {
		ItemStack stack = new ItemStack(item);
		stack.set(ModComponents.FUSION, new Fusion(ore));
		return stack;
	}

	private static ServerPlayer player(GameTestHelper helper) {
		ServerPlayer p = helper.makeMockServerPlayerInLevel();
		p.setGameMode(GameType.SURVIVAL);
		return p;
	}

	/** Veste as quatro pecas (fundidas com o minerio, ou comuns se ore for null) e deixa o tick aplicar. */
	private static void wear(ServerPlayer p, Item[] set, OreType ore) {
		for (int i = 0; i < ARMOR_SLOTS.length; i++) {
			p.setItemSlot(ARMOR_SLOTS[i], ore == null ? new ItemStack(set[i]) : fused(set[i], ore));
		}
		p.doTick();
	}

	private static void near(GameTestHelper helper, double actual, double expected, String what) {
		helper.assertTrue(Math.abs(actual - expected) < EPS, what + ": esperado " + expected + " mas foi " + actual);
	}

	/** FoodData nao expoe a exaustao; ela aparece nos dados salvos. */
	private static float exhaustion(ServerPlayer p) {
		TagValueOutput out = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
		p.getFoodData().addAdditionalSaveData(out);
		return out.buildResult().getFloatOr("foodExhaustionLevel", -1.0f);
	}

	@GameTest
	public void vidaExtraNaoSomeAoTrocarItem(GameTestHelper helper) {
		ServerPlayer p = player(helper);
		wear(p, NETHERITE_SET, OreType.VITALITA);
		near(helper, p.getMaxHealth(), 28.0, "vida maxima");
		p.setHealth(p.getMaxHealth());
		AttributeModifier before = p.getAttribute(Attributes.MAX_HEALTH).getModifier(VITALITA_HEALTH_ID);
		p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
		p.doTick();
		near(helper, p.getHealth(), 28.0, "vida depois de trocar o item da mao");
		// O jogo so corta a vida no tick seguinte, entao tirar e por no mesmo recompute nao aparece na
		// vida; o modificador da armadura nao pode nem ser trocado quando so a mao muda.
		helper.assertTrue(before != null && before == p.getAttribute(Attributes.MAX_HEALTH).getModifier(VITALITA_HEALTH_ID),
				"o modificador de vida da armadura foi tirado e posto de novo");
		helper.succeed();
	}

	@GameTest
	public void tirarPeitoralVitalitaCortaVida(GameTestHelper helper) {
		ServerPlayer p = player(helper);
		wear(p, NETHERITE_SET, OreType.VITALITA);
		p.setHealth(p.getMaxHealth());
		p.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
		p.doTick();
		near(helper, p.getMaxHealth(), 28.0 - 8.0 * 0.35, "vida maxima sem o peitoral");
		near(helper, p.getHealth(), p.getMaxHealth(), "vida");
		helper.assertTrue(p.isAlive(), "jogador devia estar vivo");
		helper.succeed();
	}

	/** Sair e entrar: salva o jogador e carrega num jogador novo, como o jogo faz antes do JOIN. */
	@GameTest
	public void vidaExtraVoltaDepoisDeSairEEntrar(GameTestHelper helper) {
		ServerPlayer p = player(helper);
		wear(p, NETHERITE_SET, OreType.VITALITA);
		p.setHealth(p.getMaxHealth());
		var registries = helper.getLevel().registryAccess();
		TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
		p.saveWithoutId(out);
		CompoundTag saved = out.buildResult();
		saved.remove("UUID");
		ServerPlayer back = player(helper);
		back.load(TagValueInput.create(ProblemReporter.DISCARDING, registries, saved));
		// O jogo le a vida antes dos modificadores (temporarios) e corta no maximo comum.
		near(helper, back.getHealth(), 20.0, "vida logo depois de carregar");
		EquipmentEffects.onJoin(back);
		near(helper, back.getMaxHealth(), 28.0, "vida maxima depois do JOIN");
		near(helper, back.getHealth(), 28.0, "vida depois do JOIN");
		helper.succeed();
	}

	/** Sair do End: o jogo recria o jogador vivo (keepEverything) e dispara AFTER_RESPAWN. */
	@GameTest
	public void vidaExtraVoltaAoSairDoEnd(GameTestHelper helper) {
		ServerPlayer p = player(helper);
		wear(p, NETHERITE_SET, OreType.VITALITA);
		p.setHealth(p.getMaxHealth());
		ServerPlayer back = helper.getLevel().getServer().getPlayerList()
				.respawn(p, true, Entity.RemovalReason.CHANGED_DIMENSION);
		near(helper, back.getMaxHealth(), 28.0, "vida maxima depois de sair do End");
		near(helper, back.getHealth(), 28.0, "vida depois de sair do End");
		helper.succeed();
	}

	@GameTest
	public void zefiritaTiraDoisCoracoes(GameTestHelper helper) {
		ServerPlayer p = player(helper);
		wear(p, NETHERITE_SET, OreType.ZEFIRITA);
		near(helper, p.getAttributeValue(Attributes.MAX_HEALTH), 16.0, "max_health");
		helper.succeed();
	}

	@GameTest
	public void vitalitaGastaFomeMaisRapido(GameTestHelper helper) {
		ServerPlayer p = player(helper);
		wear(p, IRON_SET, OreType.VITALITA);
		float before = exhaustion(p);
		p.causeFoodExhaustion(4.0f);
		near(helper, exhaustion(p) - before, 6.0, "exaustao");
		helper.succeed();
	}

	@GameTest
	public void umbritaReduzVisibilidade(GameTestHelper helper) {
		ServerPlayer p = player(helper);
		wear(p, NETHERITE_SET, OreType.UMBRITA);
		Zombie zombie = helper.spawn(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
		near(helper, p.getVisibilityPercent(zombie), 0.5, "visibilidade");
		helper.succeed();
	}

	@GameTest
	public void pluminitaPulaMaisAlto(GameTestHelper helper) {
		ServerPlayer p = player(helper);
		wear(p, NETHERITE_SET, null);
		double plainArmor = p.getAttributeValue(Attributes.ARMOR);
		wear(p, NETHERITE_SET, OreType.PLUMINITA);
		near(helper, p.getAttributeValue(Attributes.JUMP_STRENGTH), 0.62, "jump_strength");
		near(helper, p.getAttributeValue(Attributes.SAFE_FALL_DISTANCE), 7.0, "safe_fall_distance");
		near(helper, p.getAttributeValue(Attributes.ARMOR), plainArmor * 0.75, "armor");
		helper.succeed();
	}

	@GameTest
	public void alcanceZefirita(GameTestHelper helper) {
		ServerPlayer p = player(helper);
		double range = p.getAttributeBaseValue(Attributes.BLOCK_INTERACTION_RANGE);
		p.setItemSlot(EquipmentSlot.MAINHAND, fused(Items.NETHERITE_HOE, OreType.ZEFIRITA));
		p.doTick();
		near(helper, p.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE), range + 2.0, "alcance na mao principal");
		p.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
		p.setItemSlot(EquipmentSlot.OFFHAND, fused(Items.NETHERITE_HOE, OreType.ZEFIRITA));
		p.doTick();
		near(helper, p.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE), range, "alcance na mao secundaria");
		helper.succeed();
	}
}
