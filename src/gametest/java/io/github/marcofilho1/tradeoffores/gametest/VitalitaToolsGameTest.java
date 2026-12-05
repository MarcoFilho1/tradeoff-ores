package io.github.marcofilho1.tradeoffores.gametest;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;
import io.github.marcofilho1.tradeoffores.tools.VitalitaToolBehaviors;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

/** Comportamentos das ferramentas fundidas com Vitalita: picareta, machado, pa, enxada e espada. */
public class VitalitaToolsGameTest {
	private static ItemStack fused(Item item) {
		ItemStack stack = new ItemStack(item);
		stack.set(ModComponents.FUSION, new Fusion(OreType.VITALITA));
		return stack;
	}

	private static ServerPlayer player(GameTestHelper helper, ItemStack tool) {
		ServerPlayer p = helper.makeMockServerPlayerInLevel();
		p.setGameMode(GameType.SURVIVAL);
		p.setItemSlot(EquipmentSlot.MAINHAND, tool);
		// O evento de troca de equipamento aplica os atributos da ferramenta.
		p.doTick();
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

	private static int droppedCount(GameTestHelper helper, Item item) {
		int n = 0;
		for (ItemEntity e : helper.getEntities(EntityType.ITEM)) {
			if (e.getItem().is(item)) n += e.getItem().getCount();
		}
		return n;
	}

	/** Roda o teste com o sorteio fixo e sempre devolve o sorteio normal. */
	private static void withRoll(double value, Runnable test) {
		VitalitaToolBehaviors.setRandomForTesting(() -> value);
		try {
			test.run();
		} finally {
			VitalitaToolBehaviors.setRandomForTesting(null);
		}
	}

	@GameTest
	public void picaretaCuraNoMinerio(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_PICKAXE));
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.IRON_ORE);
		p.setHealth(10.0f);
		breakAt(helper, p, new BlockPos(1, 1, 1));
		helper.assertTrue(Math.abs(p.getHealth() - 11.0f) < 1e-4f, "vida devia ser 11, foi " + p.getHealth());
		helper.succeed();
	}

	@GameTest
	public void picaretaNaoCuraEmPedraComum(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_PICKAXE));
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.STONE);
		p.setHealth(10.0f);
		breakAt(helper, p, new BlockPos(1, 1, 1));
		helper.assertTrue(p.getHealth() == 10.0f, "pedra comum nao cura, vida foi " + p.getHealth());
		helper.succeed();
	}

	@GameTest
	public void picaretaRecarga(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_PICKAXE));
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.IRON_ORE);
		helper.setBlock(new BlockPos(2, 1, 1), Blocks.IRON_ORE);
		p.setHealth(10.0f);
		breakAt(helper, p, new BlockPos(1, 1, 1));
		breakAt(helper, p, new BlockPos(2, 1, 1));
		helper.assertTrue(Math.abs(p.getHealth() - 11.0f) < 1e-4f, "so o primeiro minerio cura, vida foi " + p.getHealth());
		helper.succeed();
	}

	@GameTest
	public void picaretaNaoGastaRecargaComVidaCheia(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_PICKAXE));
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.IRON_ORE);
		helper.setBlock(new BlockPos(2, 1, 1), Blocks.IRON_ORE);
		p.setHealth(p.getMaxHealth());
		breakAt(helper, p, new BlockPos(1, 1, 1));
		p.setHealth(10.0f);
		breakAt(helper, p, new BlockPos(2, 1, 1));
		helper.assertTrue(Math.abs(p.getHealth() - 11.0f) < 1e-4f,
				"com vida cheia a recarga nao devia gastar; vida devia ser 11, foi " + p.getHealth());
		helper.succeed();
	}

	@GameTest
	public void recargaDaPicaretaSobreviveAoRelogin(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_PICKAXE));
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.IRON_ORE);
		helper.setBlock(new BlockPos(2, 1, 1), Blocks.IRON_ORE);
		p.setHealth(10.0f);
		breakAt(helper, p, new BlockPos(1, 1, 1));
		// Sair do jogo dispara o evento de desconexao; a recarga (relogio do servidor) nao pode zerar.
		net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.invoker()
				.onPlayDisconnect(p.connection, helper.getLevel().getServer());
		breakAt(helper, p, new BlockPos(2, 1, 1));
		helper.assertTrue(Math.abs(p.getHealth() - 11.0f) < 1e-4f,
				"a recarga devia continuar depois do relogin; vida devia ser 11, foi " + p.getHealth());
		helper.succeed();
	}

	private static void leaves(GameTestHelper helper) {
		helper.setBlock(new BlockPos(2, 2, 2), Blocks.OAK_LEAVES);
	}

	@GameTest
	public void machadoMacasComSorteFixa(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_AXE));
		leaves(helper);
		withRoll(0.0, () -> breakAt(helper, p, new BlockPos(2, 2, 2)));
		helper.assertTrue(droppedCount(helper, Items.APPLE) >= 1, "sorteio 0 devia soltar maca extra");
		helper.succeed();
	}

	@GameTest
	public void machadoSemMacaComSorteAlto(GameTestHelper helper) {
		// Com toque suave a folha nao solta maca do jogo; so o extra da Vitalita poderia aparecer.
		ItemStack axe = fused(Items.NETHERITE_AXE);
		axe.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
				.getOrThrow(Enchantments.SILK_TOUCH), 1);
		ServerPlayer p = player(helper, axe);
		leaves(helper);
		withRoll(1.0, () -> breakAt(helper, p, new BlockPos(2, 2, 2)));
		helper.assertTrue(droppedCount(helper, Items.APPLE) == 0, "sorteio 1 nao devia soltar maca extra");
		helper.succeed();
	}

	@GameTest
	public void paSementes(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_SHOVEL));
		helper.setBlock(new BlockPos(2, 1, 2), Blocks.GRASS_BLOCK);
		withRoll(0.0, () -> breakAt(helper, p, new BlockPos(2, 1, 2)));
		helper.assertTrue(droppedCount(helper, Items.WHEAT_SEEDS) >= 1, "devia soltar semente extra");
		helper.assertTrue(droppedCount(helper, Items.OAK_SAPLING) >= 1, "devia soltar muda extra");
		helper.succeed();
	}

	@GameTest
	public void paSemSorteNaoSolta(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_SHOVEL));
		helper.setBlock(new BlockPos(2, 1, 2), Blocks.GRASS_BLOCK);
		withRoll(1.0, () -> breakAt(helper, p, new BlockPos(2, 1, 2)));
		helper.assertTrue(droppedCount(helper, Items.WHEAT_SEEDS) == 0, "sorteio 1 nao devia soltar semente");
		helper.assertTrue(droppedCount(helper, Items.OAK_SAPLING) == 0, "sorteio 1 nao devia soltar muda");
		helper.succeed();
	}

	/** Terra para arar em (2,0,2); trigo recem-plantado em (4,1,3), a 2 blocos em x e 1 em z. */
	private static BlockPos hoeSetup(GameTestHelper helper, int wheatX) {
		helper.setBlock(new BlockPos(2, 0, 2), Blocks.DIRT);
		helper.setBlock(new BlockPos(wheatX, 0, 3), Blocks.FARMLAND);
		CropBlock wheat = (CropBlock) Blocks.WHEAT;
		helper.setBlock(new BlockPos(wheatX, 1, 3), wheat.getStateForAge(0));
		return new BlockPos(2, 0, 2);
	}

	private static int wheatAge(GameTestHelper helper, int x) {
		return ((CropBlock) Blocks.WHEAT).getAge(helper.getBlockState(new BlockPos(x, 1, 3)));
	}

	private static void till(GameTestHelper helper, ServerPlayer p, BlockPos rel) {
		ItemStack tool = p.getMainHandItem();
		BlockPos abs = helper.absolutePos(rel);
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
		((HoeItem) tool.getItem()).useOn(new UseOnContext(helper.getLevel(), p, InteractionHand.MAIN_HAND, tool, hit));
	}

	@GameTest
	public void enxadaFazCrescer(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_HOE));
		BlockPos target = hoeSetup(helper, 4);
		helper.setBlock(new BlockPos(6, 0, 3), Blocks.FARMLAND);
		helper.setBlock(new BlockPos(6, 1, 3), ((CropBlock) Blocks.WHEAT).getStateForAge(0));
		withRoll(0.0, () -> till(helper, p, target));
		helper.assertBlockPresent(Blocks.FARMLAND, target);
		helper.assertTrue(wheatAge(helper, 4) == 1, "trigo a 2 blocos devia subir 1 estagio, esta em " + wheatAge(helper, 4));
		helper.assertTrue(wheatAge(helper, 6) == 0, "trigo a 4 blocos nao devia crescer, esta em " + wheatAge(helper, 6));
		helper.succeed();
	}

	@GameTest
	public void enxadaNaoMexeEmPitcherNemBambu(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_HOE));
		BlockPos target = hoeSetup(helper, 3);
		BlockPos pitcher = new BlockPos(4, 1, 2);
		BlockPos bamboo = new BlockPos(2, 1, 4);
		helper.setBlock(new BlockPos(4, 0, 2), Blocks.FARMLAND);
		helper.setBlock(new BlockPos(2, 0, 4), Blocks.DIRT);
		helper.setBlock(pitcher, Blocks.PITCHER_CROP.defaultBlockState()
				.setValue(net.minecraft.world.level.block.PitcherCropBlock.AGE, 3)
				.setValue(net.minecraft.world.level.block.DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER));
		helper.setBlock(pitcher.above(), Blocks.PITCHER_CROP.defaultBlockState()
				.setValue(net.minecraft.world.level.block.PitcherCropBlock.AGE, 3)
				.setValue(net.minecraft.world.level.block.DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
		helper.setBlock(bamboo, Blocks.BAMBOO.defaultBlockState());
		var pitcherBefore = helper.getBlockState(pitcher);
		var upperBefore = helper.getBlockState(pitcher.above());
		var bambooBefore = helper.getBlockState(bamboo);
		withRoll(0.0, () -> till(helper, p, target));
		helper.assertTrue(wheatAge(helper, 3) == 1, "o trigo ao lado devia crescer (prova que o sorteio rodou)");
		helper.assertTrue(helper.getBlockState(pitcher) == pitcherBefore, "a metade de baixo da pitcher nao devia mudar");
		helper.assertTrue(helper.getBlockState(pitcher.above()) == upperBefore, "a metade de cima da pitcher nao devia mudar");
		helper.assertTrue(helper.getBlockState(bamboo) == bambooBefore, "o bambu nao devia mudar");
		helper.succeed();
	}

	@GameTest
	public void enxadaSemSorteNaoCresce(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_HOE));
		BlockPos target = hoeSetup(helper, 3);
		withRoll(1.0, () -> till(helper, p, target));
		helper.assertTrue(wheatAge(helper, 3) == 0, "sorteio 1 nao devia fazer crescer");
		helper.succeed();
	}

	@GameTest
	public void enxadaAgachadoSoAra(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_HOE));
		BlockPos target = hoeSetup(helper, 3);
		p.setShiftKeyDown(true);
		float before = exhaustion(p);
		withRoll(0.0, () -> till(helper, p, target));
		helper.assertBlockPresent(Blocks.FARMLAND, target);
		helper.assertTrue(wheatAge(helper, 3) == 0, "agachado nao devia fazer crescer");
		helper.assertTrue(exhaustion(p) == before, "agachado nao gasta exaustao");
		helper.succeed();
	}

	@GameTest
	public void enxadaRespeitaProtecao(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_HOE));
		BlockPos target = hoeSetup(helper, 3);
		p.getAbilities().mayBuild = false;
		withRoll(0.0, () -> till(helper, p, target));
		helper.assertTrue(wheatAge(helper, 3) == 0, "sem permissao de construir nao devia crescer");
		helper.succeed();
	}

	@GameTest
	public void enxadaProtegidaNaoGastaFome(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_HOE));
		BlockPos target = hoeSetup(helper, 3);
		p.getAbilities().mayBuild = false;
		float before = exhaustion(p);
		withRoll(0.0, () -> till(helper, p, target));
		helper.assertTrue(exhaustion(p) == before, "area protegida nao gasta exaustao, mudou " + (exhaustion(p) - before));
		helper.succeed();
	}

	/** Decisao do dono (2026-12-05): sem lavoura que a enxada faz crescer, arar nao gasta fome. */
	@GameTest
	public void enxadaSemPlantasNaoGastaFome(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_HOE));
		BlockPos target = new BlockPos(2, 0, 2);
		helper.setBlock(target, Blocks.DIRT);
		float before = exhaustion(p);
		withRoll(0.0, () -> till(helper, p, target));
		helper.assertBlockPresent(Blocks.FARMLAND, target);
		helper.assertTrue(exhaustion(p) == before, "sem plantas nao gasta exaustao, mudou " + (exhaustion(p) - before));
		helper.succeed();
	}

	/** O trigo (x = 3) fica dentro da area protegida do spawn; a terra clicada (x = 2) esta fora. */
	@GameTest
	public void enxadaPlantaSoEmAreaProtegidaNaoGastaFome(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_HOE));
		BlockPos target = hoeSetup(helper, 3);
		int protectedX = helper.absolutePos(new BlockPos(3, 0, 0)).getX();
		float before = exhaustion(p);
		SpawnProtectionTestState.whileProtected(p.getUUID(), pos -> pos.getX() >= protectedX,
				() -> withRoll(0.0, () -> till(helper, p, target)));
		helper.assertBlockPresent(Blocks.FARMLAND, target);
		helper.assertTrue(wheatAge(helper, 3) == 0, "o trigo protegido nao devia crescer");
		helper.assertTrue(exhaustion(p) == before, "planta so em area protegida nao gasta exaustao, mudou " + (exhaustion(p) - before));
		helper.succeed();
	}

	/** Trigo maduro nao cresce mais, entao nao conta como lavoura que a enxada faz crescer. */
	@GameTest
	public void enxadaPlantaMaduraNaoGastaFome(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_HOE));
		BlockPos target = hoeSetup(helper, 3);
		CropBlock wheat = (CropBlock) Blocks.WHEAT;
		helper.setBlock(new BlockPos(3, 1, 3), wheat.getStateForAge(wheat.getMaxAge()));
		float before = exhaustion(p);
		withRoll(0.0, () -> till(helper, p, target));
		helper.assertBlockPresent(Blocks.FARMLAND, target);
		helper.assertTrue(exhaustion(p) == before, "trigo maduro nao gasta exaustao, mudou " + (exhaustion(p) - before));
		helper.succeed();
	}

	/** Planta permitida gasta fome mesmo quando o sorteio nao a faz crescer (o custo nao depende de sorte). */
	@GameTest
	public void enxadaPlantaPermitidaGastaFomeSemSorte(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_HOE));
		BlockPos target = hoeSetup(helper, 3);
		float before = exhaustion(p);
		withRoll(1.0, () -> till(helper, p, target));
		helper.assertTrue(wheatAge(helper, 3) == 0, "sorteio 1 nao devia fazer crescer");
		helper.assertTrue(exhaustion(p) > before, "planta permitida devia gastar exaustao");
		helper.succeed();
	}

	@GameTest
	public void enxadaGastaMeiaExaustao(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_HOE));
		BlockPos target = hoeSetup(helper, 3);
		float before = exhaustion(p);
		withRoll(1.0, () -> till(helper, p, target));
		float spent = exhaustion(p) - before;
		helper.assertTrue(Math.abs(spent - 0.5f) < 1e-4f, "exaustao devia ser 0,5, foi " + spent);
		helper.succeed();
	}

	@GameTest
	public void espadaCura(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_SWORD));
		p.setHealth(10.0f);
		Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(2.5, 1, 2.5));
		DamageSource source = helper.getLevel().damageSources().playerAttack(p);
		zombie.hurtServer(helper.getLevel(), source, 8.0f);
		helper.assertTrue(Math.abs(p.getHealth() - 11.2f) < 1e-3f, "vida devia ser 11,2, foi " + p.getHealth());
		helper.succeed();
	}

	@GameTest
	public void espadaNaoCuraComEspadaComum(GameTestHelper helper) {
		ServerPlayer p = player(helper, new ItemStack(Items.NETHERITE_SWORD));
		p.setHealth(10.0f);
		Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(2.5, 1, 2.5));
		zombie.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(p), 8.0f);
		helper.assertTrue(p.getHealth() == 10.0f, "espada comum nao cura, vida foi " + p.getHealth());
		helper.succeed();
	}

	@GameTest
	public void espadaNaoCuraComProjetil(GameTestHelper helper) {
		ServerPlayer p = player(helper, fused(Items.NETHERITE_SWORD));
		p.setHealth(10.0f);
		Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(2.5, 1, 2.5));
		// Dano de jogador que nao e corpo a corpo: fonte de flecha do proprio jogador.
		DamageSource arrow = helper.getLevel().damageSources().arrow(
				EntityType.ARROW.create(helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED), p);
		zombie.hurtServer(helper.getLevel(), arrow, 8.0f);
		helper.assertTrue(p.getHealth() == 10.0f, "projetil nao cura, vida foi " + p.getHealth());
		helper.succeed();
	}
}
