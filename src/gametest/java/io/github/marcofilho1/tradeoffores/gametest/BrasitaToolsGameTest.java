package io.github.marcofilho1.tradeoffores.gametest;


import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;
import io.github.marcofilho1.tradeoffores.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueOutput;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

/** Comportamentos das ferramentas fundidas com Brasita: picareta, enxada, machado e pa. */
public class BrasitaToolsGameTest {
	private static ItemStack fused(Item item) {
		ItemStack stack = new ItemStack(item);
		stack.set(ModComponents.FUSION, new Fusion(OreType.BRASITA));
		return stack;
	}

	private static ServerPlayer player(GameTestHelper helper, ItemStack tool) {
		ServerPlayer p = helper.makeMockServerPlayerInLevel();
		p.setGameMode(GameType.SURVIVAL);
		p.setItemSlot(EquipmentSlot.MAINHAND, tool);
		return p;
	}

	/** Parede de pedra 3×3 em x 1..3, y 1..3, z 3. O jogador fica em z 1,5 olhando para o sul, mirando (2, 2, 3). */
	private static ServerPlayer facingWall(GameTestHelper helper, ItemStack tool) {
		for (int x = 1; x <= 3; x++) {
			for (int y = 1; y <= 3; y++) {
				helper.setBlock(new BlockPos(x, y, 3), Blocks.STONE);
			}
		}
		ServerPlayer p = player(helper, tool);
		Vec3 eye = helper.absoluteVec(new Vec3(2.5, 2.5, 1.5));
		p.snapTo(eye.x, eye.y - p.getEyeHeight(), eye.z, 0.0f, 0.0f);
		return p;
	}

	/** FoodData nao expoe a exaustao; ela aparece nos dados salvos. */
	private static float exhaustion(ServerPlayer p) {
		TagValueOutput out = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
		p.getFoodData().addAdditionalSaveData(out);
		return out.buildResult().getFloatOr("foodExhaustionLevel", -1.0f);
	}

	private static void breakAt(GameTestHelper helper, ServerPlayer p, BlockPos rel) {
		p.gameMode.destroyBlock(helper.absolutePos(rel));
	}

	private static int countWall(GameTestHelper helper, Block block) {
		int n = 0;
		for (int x = 1; x <= 3; x++) {
			for (int y = 1; y <= 3; y++) {
				if (helper.getBlockState(new BlockPos(x, y, 3)).is(block)) n++;
			}
		}
		return n;
	}

	@GameTest
	public void picaretaQuebraPedra3x3(GameTestHelper helper) {
		ServerPlayer p = facingWall(helper, fused(Items.NETHERITE_PICKAXE));
		breakAt(helper, p, new BlockPos(2, 2, 3));
		helper.assertTrue(countWall(helper, Blocks.STONE) == 0, "os 9 blocos deviam sair, sobraram " + countWall(helper, Blocks.STONE));
		// 1 de durabilidade por bloco quebrado.
		int damage = p.getMainHandItem().getDamageValue();
		helper.assertTrue(damage == 9, "picareta devia gastar 9, gastou " + damage);
		helper.succeed();
	}

	@GameTest
	public void picaretaNaoQuebraMinerioNemBau(GameTestHelper helper) {
		ServerPlayer p = facingWall(helper, fused(Items.NETHERITE_PICKAXE));
		helper.setBlock(new BlockPos(1, 1, 3), Blocks.IRON_ORE);
		helper.setBlock(new BlockPos(3, 3, 3), Blocks.CHEST);
		helper.setBlock(new BlockPos(3, 1, 3), Blocks.BEDROCK);
		breakAt(helper, p, new BlockPos(2, 2, 3));
		helper.assertBlockPresent(Blocks.IRON_ORE, new BlockPos(1, 1, 3));
		helper.assertBlockPresent(Blocks.CHEST, new BlockPos(3, 3, 3));
		helper.assertBlockPresent(Blocks.BEDROCK, new BlockPos(3, 1, 3));
		helper.assertTrue(countWall(helper, Blocks.STONE) == 0, "a pedra em volta devia sair, sobraram " + countWall(helper, Blocks.STONE));
		helper.succeed();
	}

	@GameTest
	public void picaretaNaoQuebraBrasitaDeDeepslateNemDePedra(GameTestHelper helper) {
		ServerPlayer p = facingWall(helper, fused(Items.NETHERITE_PICKAXE));
		helper.setBlock(new BlockPos(1, 1, 3), ModBlocks.deepslateBrasitaOre());
		helper.setBlock(new BlockPos(3, 3, 3), ModBlocks.oreBlock(OreType.BRASITA));
		breakAt(helper, p, new BlockPos(2, 2, 3));
		helper.assertBlockPresent(ModBlocks.deepslateBrasitaOre(), new BlockPos(1, 1, 3));
		helper.assertBlockPresent(ModBlocks.oreBlock(OreType.BRASITA), new BlockPos(3, 3, 3));
		helper.assertTrue(countWall(helper, Blocks.STONE) == 0, "a pedra em volta devia sair, sobraram " + countWall(helper, Blocks.STONE));
		helper.succeed();
	}

	@GameTest
	public void picaretaAgachadoQuebraUm(GameTestHelper helper) {
		ServerPlayer p = facingWall(helper, fused(Items.NETHERITE_PICKAXE));
		p.setShiftKeyDown(true);
		breakAt(helper, p, new BlockPos(2, 2, 3));
		helper.assertTrue(countWall(helper, Blocks.STONE) == 8, "agachado so 1 bloco sai, sobraram " + countWall(helper, Blocks.STONE));
		helper.succeed();
	}

	/** Jogador sem permissao de construir (mayBuild falso): {@code mayUseItemAt} veta os blocos extras. */
	@GameTest
	public void picaretaRespeitaProtecao(GameTestHelper helper) {
		ServerPlayer p = facingWall(helper, fused(Items.NETHERITE_PICKAXE));
		p.getAbilities().mayBuild = false;
		breakAt(helper, p, new BlockPos(2, 2, 3));
		helper.assertBlockPresent(Blocks.AIR, new BlockPos(2, 2, 3));
		helper.assertTrue(countWall(helper, Blocks.STONE) == 8, "so o bloco mirado devia sair, sobraram " + countWall(helper, Blocks.STONE));
		helper.succeed();
	}

	/** Os extras da coluna x = 3 ficam dentro da area protegida; o bloco mirado (x = 2) esta fora. */
	@GameTest
	public void picaretaBrasitaRespeitaSpawn(GameTestHelper helper) {
		ServerPlayer p = facingWall(helper, fused(Items.NETHERITE_PICKAXE));
		int protectedX = helper.absolutePos(new BlockPos(3, 0, 0)).getX();
		SpawnProtectionTestState.whileProtected(p.getUUID(), pos -> pos.getX() >= protectedX,
				() -> breakAt(helper, p, new BlockPos(2, 2, 3)));
		for (int y = 1; y <= 3; y++) {
			helper.assertBlockPresent(Blocks.STONE, new BlockPos(3, y, 3));
		}
		helper.assertTrue(countWall(helper, Blocks.STONE) == 3, "so a coluna protegida devia ficar, sobraram " + countWall(helper, Blocks.STONE));
		helper.succeed();
	}

	/** Parede 5×5 de pedra: so o 3×3 do meio sai; o anel de 16 blocos fica. */
	@GameTest
	public void picaretaNaoPassaDoTresPorTres(GameTestHelper helper) {
		for (int x = 0; x <= 4; x++) {
			for (int y = 1; y <= 5; y++) {
				helper.setBlock(new BlockPos(x, y, 3), Blocks.STONE);
			}
		}
		ServerPlayer p = player(helper, fused(Items.NETHERITE_PICKAXE));
		Vec3 eye = helper.absoluteVec(new Vec3(2.5, 3.5, 1.5));
		p.snapTo(eye.x, eye.y - p.getEyeHeight(), eye.z, 0.0f, 0.0f);
		breakAt(helper, p, new BlockPos(2, 3, 3));
		int ring = 0;
		for (int x = 0; x <= 4; x++) {
			for (int y = 1; y <= 5; y++) {
				boolean inner = x >= 1 && x <= 3 && y >= 2 && y <= 4;
				boolean stone = helper.getBlockState(new BlockPos(x, y, 3)).is(Blocks.STONE);
				helper.assertTrue(stone != inner, "bloco (" + x + ", " + y + ") " + (inner ? "devia sair" : "devia ficar"));
				if (stone) ring++;
			}
		}
		helper.assertTrue(ring == 16, "o anel devia ter 16 blocos, tem " + ring);
		helper.succeed();
	}

	@GameTest
	public void picaretaDeFerroQuebraLinha(GameTestHelper helper) {
		ServerPlayer p = facingWall(helper, fused(Items.IRON_PICKAXE));
		breakAt(helper, p, new BlockPos(2, 2, 3));
		helper.assertTrue(countWall(helper, Blocks.STONE) == 6, "ferro quebra 3, sobraram " + countWall(helper, Blocks.STONE));
		for (int x = 1; x <= 3; x++) {
			helper.assertBlockPresent(Blocks.AIR, new BlockPos(x, 2, 3));
		}
		helper.succeed();
	}

	/** Piso de pedra 3×3 em x 1..3, y 1, z 1..3. O jogador olha para baixo, mirando (2, 1, 2), virado para o lado dado. */
	private static ServerPlayer lookingDownAtFloor(GameTestHelper helper, ItemStack tool, float yaw) {
		for (int x = 1; x <= 3; x++) {
			for (int z = 1; z <= 3; z++) {
				helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
			}
		}
		ServerPlayer p = player(helper, tool);
		Vec3 eye = helper.absoluteVec(new Vec3(2.5, 3.5, 2.5));
		p.snapTo(eye.x, eye.y - p.getEyeHeight(), eye.z, yaw, 90.0f);
		return p;
	}

	@GameTest
	public void picaretaDeFerroParaBaixoSegueOlhar(GameTestHelper helper) {
		// Virado para o leste (yaw -90): a linha fica no eixo z.
		ServerPlayer p = lookingDownAtFloor(helper, fused(Items.IRON_PICKAXE), -90.0f);
		breakAt(helper, p, new BlockPos(2, 1, 2));
		helper.assertBlockPresent(Blocks.AIR, new BlockPos(2, 1, 1));
		helper.assertBlockPresent(Blocks.AIR, new BlockPos(2, 1, 3));
		helper.assertBlockPresent(Blocks.STONE, new BlockPos(1, 1, 2));
		helper.assertBlockPresent(Blocks.STONE, new BlockPos(3, 1, 2));
		helper.succeed();
	}

	@GameTest
	public void picaretaDeFerroParaBaixoViradaParaNorte(GameTestHelper helper) {
		// Virado para o norte (yaw 180): a linha fica no eixo x.
		ServerPlayer p = lookingDownAtFloor(helper, fused(Items.IRON_PICKAXE), 180.0f);
		breakAt(helper, p, new BlockPos(2, 1, 2));
		helper.assertBlockPresent(Blocks.AIR, new BlockPos(1, 1, 2));
		helper.assertBlockPresent(Blocks.AIR, new BlockPos(3, 1, 2));
		helper.assertBlockPresent(Blocks.STONE, new BlockPos(2, 1, 1));
		helper.assertBlockPresent(Blocks.STONE, new BlockPos(2, 1, 3));
		helper.succeed();
	}

	private static int countWheat(GameTestHelper helper) {
		int n = 0;
		for (int x = 1; x <= 3; x++) {
			for (int z = 1; z <= 3; z++) {
				if (helper.getBlockState(new BlockPos(x, 2, z)).is(Blocks.WHEAT)) n++;
			}
		}
		return n;
	}

	@GameTest
	public void enxadaColheMaduras3x3(GameTestHelper helper) {
		CropBlock wheat = (CropBlock) Blocks.WHEAT;
		for (int x = 1; x <= 3; x++) {
			for (int z = 1; z <= 3; z++) {
				helper.setBlock(new BlockPos(x, 1, z), Blocks.FARMLAND);
				helper.setBlock(new BlockPos(x, 2, z), wheat.getStateForAge(wheat.getMaxAge()));
			}
		}
		helper.setBlock(new BlockPos(1, 2, 3), wheat.getStateForAge(0));
		ServerPlayer p = player(helper, fused(Items.DIAMOND_HOE));
		float before = exhaustion(p);
		breakAt(helper, p, new BlockPos(2, 2, 2));
		helper.assertTrue(countWheat(helper) == 1, "8 colhidos e o verde fica, sobraram " + countWheat(helper));
		helper.assertBlockPresent(Blocks.WHEAT, new BlockPos(1, 2, 3));
		// 0,1 por planta extra (7 extras), mais a exaustao normal de cada quebra.
		float spent = exhaustion(p) - before;
		helper.assertTrue(spent >= 0.7f - 1e-4f && spent < 0.8f, "exaustao devia ser ~0,7, foi " + spent);
		helper.succeed();
	}

	/** Recarga do escudo do alvo, em ticks, medida pelo andamento da recarga depois de 10 ticks. */
	private static double shieldCooldownTicks(GameTestHelper helper, ItemStack axe, int x) {
		ServerPlayer attacker = player(helper, axe);
		ServerPlayer target = player(helper, ItemStack.EMPTY);
		ItemStack shield = new ItemStack(Items.SHIELD);
		BlocksAttacks blocks = shield.get(DataComponents.BLOCKS_ATTACKS);
		// Sem atraso para levantar o escudo: o alvo bloqueia logo.
		shield.set(DataComponents.BLOCKS_ATTACKS, new BlocksAttacks(0.0f, blocks.disableCooldownScale(),
				blocks.damageReductions(), blocks.itemDamage(), blocks.bypassedBy(), blocks.blockSound(), blocks.disableSound()));
		target.setItemSlot(EquipmentSlot.OFFHAND, shield);
		// Jogador falso recem-criado e invulneravel ate o cliente "carregar".
		target.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
		Vec3 a = helper.absoluteVec(new Vec3(x + 0.5, 1, 1.5));
		Vec3 t = helper.absoluteVec(new Vec3(x + 0.5, 1, 3.0));
		attacker.snapTo(a.x, a.y, a.z, 0.0f, 0.0f);
		target.snapTo(t.x, t.y, t.z, 180.0f, 0.0f);
		target.setYHeadRot(180.0f); // o bloqueio usa a direcao da cabeca
		target.startUsingItem(InteractionHand.OFF_HAND);
		helper.assertTrue(target.isBlocking(), "o alvo devia estar bloqueando");
		attacker.attack(target);
		ItemStack held = target.getOffhandItem();
		helper.assertTrue(target.getCooldowns().isOnCooldown(held), "o escudo do alvo devia ficar desligado");
		int ticks = 10;
		for (int i = 0; i < ticks; i++) target.getCooldowns().tick();
		float left = target.getCooldowns().getCooldownPercent(held, 0.0f);
		return ticks / (1.0 - left);
	}

	@GameTest
	public void machadoDesligaEscudoPorMaisTempo(GameTestHelper helper) {
		double plain = shieldCooldownTicks(helper, new ItemStack(Items.NETHERITE_AXE), 1);
		double brasita = shieldCooldownTicks(helper, fused(Items.NETHERITE_AXE), 4);
		Weapon weapon = Items.NETHERITE_AXE.components().get(DataComponents.WEAPON);
		double expectedPlain = weapon.disableBlockingForSeconds() * 20.0;
		helper.assertTrue(Math.abs(plain - expectedPlain) < 1.0, "machado comum devia desligar por " + expectedPlain + " ticks, foi " + plain);
		helper.assertTrue(Math.abs(brasita - 2.0 * plain) < 1.0, "Brasita netherite devia dobrar (" + 2.0 * plain + "), foi " + brasita);
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void paEmpurraCercaDeDoisBlocos(GameTestHelper helper) {
		for (int x = 0; x <= 7; x++) {
			for (int z = 0; z <= 7; z++) {
				helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
			}
		}
		ServerPlayer p = player(helper, fused(Items.DIAMOND_SHOVEL));
		// Aplica os atributos do item na mao (evento de troca de equipamento) e carrega o golpe.
		for (int i = 0; i < 25; i++) p.doTick();
		Vec3 a = helper.absoluteVec(new Vec3(2.5, 1, 1.5));
		p.snapTo(a.x, a.y, a.z, 0.0f, 0.0f);
		// Sem vontade propria: o zumbi nao anda, mas a fisica do empurrao vale.
		Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(2.5, 1, 2.5));
		Vec3 start = zombie.position();
		p.attack(zombie);
		double[] max = {0.0};
		helper.onEachTick(() -> {
			double dx = zombie.getX() - start.x;
			double dz = zombie.getZ() - start.z;
			max[0] = Math.max(max[0], Math.sqrt(dx * dx + dz * dz));
		});
		helper.runAfterDelay(30, () -> {
			helper.assertTrue(max[0] >= 1.5 && max[0] <= 3.0, "zumbi devia ser empurrado de 1,5 a 3 blocos, foi " + max[0]);
			helper.succeed();
		});
	}
}
