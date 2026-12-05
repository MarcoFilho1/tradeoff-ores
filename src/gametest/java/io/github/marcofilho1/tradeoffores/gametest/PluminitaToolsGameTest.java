package io.github.marcofilho1.tradeoffores.gametest;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

/** Comportamentos das ferramentas fundidas com Pluminita: picareta, pa e espada. */
public class PluminitaToolsGameTest {
	private static ItemStack fused(Item item) {
		ItemStack stack = new ItemStack(item);
		stack.set(ModComponents.FUSION, new Fusion(OreType.PLUMINITA));
		return stack;
	}

	/** Jogador em modo sobrevivencia com a ferramenta na mao; os ticks aplicam os atributos e carregam o golpe. */
	private static ServerPlayer player(GameTestHelper helper, ItemStack tool, Vec3 rel) {
		ServerPlayer p = helper.makeMockServerPlayerInLevel();
		p.setGameMode(GameType.SURVIVAL);
		p.setItemSlot(EquipmentSlot.MAINHAND, tool);
		for (int i = 0; i < 25; i++) p.doTick();
		Vec3 a = helper.absoluteVec(rel);
		p.snapTo(a.x, a.y, a.z, 0.0f, 0.0f);
		return p;
	}

	/** Mesmas condicoes do golpe critico do jogo: caindo e fora do chao. */
	private static void makeFalling(ServerPlayer p) {
		p.setOnGround(false);
		p.fallDistance = 1.0;
	}

	private static float speedOnStone(ServerPlayer p, boolean onGround) {
		p.setOnGround(onGround);
		return p.getDestroySpeed(Blocks.STONE.defaultBlockState());
	}

	@GameTest
	public void picaretaNoArCavaComoNoChao(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_PICKAXE), new Vec3(1.5, 1, 1.5));
		float ground = speedOnStone(p, true);
		float air = speedOnStone(p, false);
		helper.assertTrue(Math.abs(ground - air) < 1e-4f, "netherite no ar devia cavar como no chao: " + ground + " vs " + air);

		ServerPlayer iron = player(helper, fused(Items.IRON_PICKAXE), new Vec3(2.5, 1, 1.5));
		float ironRatio = speedOnStone(iron, true) / speedOnStone(iron, false);
		helper.assertTrue(Math.abs(ironRatio - Math.sqrt(5.0)) < 1e-3, "ferro no ar devia dividir por 5^0,5, dividiu por " + ironRatio);

		ServerPlayer plain = player(helper, new ItemStack(Items.NETHERITE_PICKAXE), new Vec3(3.5, 1, 1.5));
		float plainRatio = speedOnStone(plain, true) / speedOnStone(plain, false);
		helper.assertTrue(Math.abs(plainRatio - 5.0) < 1e-3, "picareta comum no ar devia dividir por 5, dividiu por " + plainRatio);
		helper.succeed();
	}

	@GameTest
	public void machadoNoArCortaComoNoChao(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_AXE), new Vec3(1.5, 1, 1.5));
		p.setOnGround(true);
		float ground = p.getDestroySpeed(Blocks.OAK_LOG.defaultBlockState());
		p.setOnGround(false);
		float air = p.getDestroySpeed(Blocks.OAK_LOG.defaultBlockState());
		helper.assertTrue(Math.abs(ground - air) < 1e-4f, "machado netherite no ar devia cortar como no chao: " + ground + " vs " + air);
		helper.succeed();
	}

	private static InteractionResult useInAir(ServerPlayer p) {
		return p.gameMode.useItem(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND);
	}

	@GameTest
	public void paLancaParaCima(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.DIAMOND_SHOVEL), new Vec3(1.5, 1, 1.5));
		p.setDeltaMovement(Vec3.ZERO);
		p.fallDistance = 3.0;
		p.setShiftKeyDown(true);
		ItemStack shovel = p.getMainHandItem();
		InteractionResult result = useInAir(p);
		helper.assertTrue(result.consumesAction(), "o uso devia ser aceito, foi " + result);
		helper.assertTrue(p.getDeltaMovement().y > 0.4, "velocidade vertical devia passar de 0,4, foi " + p.getDeltaMovement().y);
		helper.assertTrue(p.hurtMarked, "a velocidade nova devia ir para o cliente (hurtMarked)");
		helper.assertTrue(p.fallDistance == 0.0, "a distancia de queda devia zerar, ficou " + p.fallDistance);
		helper.assertTrue(shovel.getDamageValue() == 2, "a pa devia gastar 2, gastou " + shovel.getDamageValue());
		helper.assertTrue(p.getCooldowns().isOnCooldown(shovel), "a pa devia ficar em recarga");
		helper.succeed();
	}

	@GameTest
	public void paUsaVelocidadeConhecidaDoCliente(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.DIAMOND_SHOVEL), new Vec3(1.5, 1, 1.5));
		p.setShiftKeyDown(true);
		// A velocidade real vem do cliente (setKnownMovement); getDeltaMovement do servidor nao e confiavel.
		p.setKnownMovement(new Vec3(0.2, 0.0, -0.1));
		p.setDeltaMovement(new Vec3(0.0, 0.545, 0.0));
		useInAir(p);
		Vec3 first = p.getDeltaMovement();
		helper.assertTrue(Math.abs(first.y - 0.42) < 1e-6, "vertical devia ser 0,42, foi " + first.y);
		helper.assertTrue(Math.abs(first.x - 0.2) < 1e-6 && Math.abs(first.z + 0.1) < 1e-6,
				"horizontal devia vir da velocidade conhecida, foi " + first);

		// Segundo lancamento depois da recarga, com velocidade velha sobrando no servidor: mesma altura.
		p.getCooldowns().removeCooldown(p.getCooldowns().getCooldownGroup(p.getMainHandItem()));
		p.setDeltaMovement(new Vec3(0.0, 0.545, 0.0));
		useInAir(p);
		helper.assertTrue(Math.abs(p.getDeltaMovement().y - first.y) < 1e-6,
				"o segundo lancamento devia dar a mesma velocidade vertical: " + first.y + " vs " + p.getDeltaMovement().y);

		// Caindo (velocidade conhecida negativa), o lancamento nao soma a queda.
		p.getCooldowns().removeCooldown(p.getCooldowns().getCooldownGroup(p.getMainHandItem()));
		p.setKnownMovement(new Vec3(0.0, -0.8, 0.0));
		useInAir(p);
		helper.assertTrue(Math.abs(p.getDeltaMovement().y - 0.42) < 1e-6,
				"caindo, a velocidade vertical devia ser 0,42, foi " + p.getDeltaMovement().y);
		helper.succeed();
	}

	@GameTest
	public void paEmRecargaNaoLanca(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.DIAMOND_SHOVEL), new Vec3(1.5, 1, 1.5));
		p.setShiftKeyDown(true);
		ItemStack shovel = p.getMainHandItem();
		useInAir(p);
		p.setDeltaMovement(Vec3.ZERO);
		useInAir(p);
		helper.assertTrue(p.getDeltaMovement().y == 0.0, "em recarga nao devia lancar, velocidade " + p.getDeltaMovement().y);
		helper.assertTrue(shovel.getDamageValue() == 2, "em recarga nao devia gastar, gastou " + shovel.getDamageValue());
		helper.succeed();
	}

	@GameTest
	public void paSemAgacharNaoLanca(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.DIAMOND_SHOVEL), new Vec3(1.5, 1, 1.5));
		p.setDeltaMovement(Vec3.ZERO);
		useInAir(p);
		helper.assertTrue(p.getDeltaMovement().y == 0.0, "sem agachar nao devia lancar, velocidade " + p.getDeltaMovement().y);
		helper.assertTrue(p.getMainHandItem().getDamageValue() == 0, "sem agachar nao devia gastar");
		helper.succeed();
	}

	@GameTest
	public void paNoBlocoLancaSemFazerCaminho(GameTestHelper helper) {
		BlockPos grass = new BlockPos(1, 1, 2);
		helper.setBlock(grass, Blocks.GRASS_BLOCK);
		ServerPlayer p = player(helper, fused(Items.NETHERITE_SHOVEL), new Vec3(1.5, 2, 1.5));
		p.setDeltaMovement(Vec3.ZERO);
		p.setShiftKeyDown(true);
		BlockPos abs = helper.absolutePos(grass);
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5, 0), Direction.UP, abs, false);
		p.gameMode.useItemOn(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
		helper.assertBlockPresent(Blocks.GRASS_BLOCK, grass);
		helper.assertTrue(p.getDeltaMovement().y > 0.4, "no bloco devia lancar, velocidade " + p.getDeltaMovement().y);
		helper.assertTrue(p.getCooldowns().isOnCooldown(p.getMainHandItem()), "a pa devia ficar em recarga");

		// Em recarga, Shift + clique no bloco tambem nao faz caminho.
		p.gameMode.useItemOn(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
		helper.assertBlockPresent(Blocks.GRASS_BLOCK, grass);
		helper.succeed();
	}

	/** Dano que o golpe do jogador causa num zumbi parado. */
	private static float meleeDamage(GameTestHelper helper, ItemStack sword, boolean falling, int x) {
		ServerPlayer p = player(helper, sword, new Vec3(x + 0.5, 1, 1.5));
		if (falling) {
			makeFalling(p);
		} else {
			p.setOnGround(true);
		}
		Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(x + 0.5, 1, 2.5));
		float before = zombie.getHealth();
		p.attack(zombie);
		return before - zombie.getHealth();
	}

	@GameTest
	public void espadaNoArDaMaisDano(GameTestHelper helper) {
		float plain = meleeDamage(helper, new ItemStack(Items.NETHERITE_SWORD), true, 1);
		float pluminita = meleeDamage(helper, fused(Items.NETHERITE_SWORD), true, 4);
		helper.assertTrue(plain > 0.0f, "o golpe comum devia causar dano");
		helper.assertTrue(Math.abs(pluminita - 1.5f * plain) < 0.01f,
				"caindo, a espada netherite devia causar 1,5 x " + plain + ", causou " + pluminita);
		helper.succeed();
	}

	@GameTest
	public void espadaNoChaoDaMenosDano(GameTestHelper helper) {
		float plain = meleeDamage(helper, new ItemStack(Items.NETHERITE_SWORD), false, 1);
		float pluminita = meleeDamage(helper, fused(Items.NETHERITE_SWORD), false, 4);
		helper.assertTrue(Math.abs(pluminita - 0.85f * plain) < 0.01f,
				"no chao, a espada devia causar 0,85 x " + plain + ", causou " + pluminita);
		helper.succeed();
	}

	/** Flecha atirada pelo jogador (caindo, espada na mao) que desce sobre um husk parado (nao pega fogo no sol). */
	private static Husk arrowAt(GameTestHelper helper, ItemStack sword, int x) {
		ServerPlayer p = player(helper, sword, new Vec3(x + 0.5, 1, 1.5));
		makeFalling(p);
		Husk husk = helper.spawnWithNoFreeWill(EntityType.HUSK, new Vec3(x + 0.5, 1, 3.5));
		Arrow arrow = new Arrow(helper.getLevel(), p, new ItemStack(Items.ARROW), null);
		Vec3 start = helper.absoluteVec(new Vec3(x + 0.5, 4.5, 3.5));
		arrow.setPos(start.x, start.y, start.z);
		arrow.setDeltaMovement(0.0, -1.5, 0.0);
		helper.getLevel().addFreshEntity(arrow);
		return husk;
	}

	@GameTest(maxTicks = 60)
	public void flechaNaoMuda(GameTestHelper helper) {
		Husk plain = arrowAt(helper, new ItemStack(Items.NETHERITE_SWORD), 1);
		Husk pluminita = arrowAt(helper, fused(Items.NETHERITE_SWORD), 4);
		helper.runAfterDelay(20, () -> {
			float plainDamage = plain.getMaxHealth() - plain.getHealth();
			float pluminitaDamage = pluminita.getMaxHealth() - pluminita.getHealth();
			helper.assertTrue(plainDamage > 0.0f, "a flecha devia acertar o husk");
			helper.assertTrue(Math.abs(plainDamage - pluminitaDamage) < 0.01f,
					"a flecha devia causar o mesmo dano: " + plainDamage + " vs " + pluminitaDamage);
			helper.succeed();
		});
	}

	@GameTest
	public void picaretaGastaUmaVezEMeia(GameTestHelper helper) {
		// 100 blocos em vez de 20: com 20 o sorteio cai fora de 1,3..1,7 em cerca de 7% das vezes.
		int blocks = 0;
		for (int x = 1; x <= 5; x++) {
			for (int y = 1; y <= 4; y++) {
				for (int z = 1; z <= 5; z++) {
					helper.setBlock(new BlockPos(x, y, z), Blocks.STONE);
					blocks++;
				}
			}
		}
		ServerPlayer p = player(helper, fused(Items.NETHERITE_PICKAXE), new Vec3(3.5, 6, 3.5));
		for (int x = 1; x <= 5; x++) {
			for (int y = 1; y <= 4; y++) {
				for (int z = 1; z <= 5; z++) {
					p.gameMode.destroyBlock(helper.absolutePos(new BlockPos(x, y, z)));
				}
			}
		}
		double perBlock = (double) p.getMainHandItem().getDamageValue() / blocks;
		helper.assertTrue(perBlock >= 1.3 && perBlock <= 1.7, "media por bloco devia ficar entre 1,3 e 1,7, foi " + perBlock);
		helper.succeed();
	}
}
