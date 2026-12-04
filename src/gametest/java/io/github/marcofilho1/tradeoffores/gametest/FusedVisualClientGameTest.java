package io.github.marcofilho1.tradeoffores.gametest;

import java.nio.file.Path;
import java.util.List;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.equipment.trim.TrimPatterns;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/**
 * Conferencia visual (nao compara pixels): suportes de armadura com conjuntos fundidos com
 * Celerita (sem e com enfeite do jogo), um conjunto comum e ferramentas fundidas na mao.
 * As capturas ficam em build/run/clientGameTest/screenshots.
 */
public class FusedVisualClientGameTest implements FabricClientGameTest {
	private static final Item[][] SETS = {
			{Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS, Items.IRON_PICKAXE},
			{Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, Items.DIAMOND_PICKAXE},
			{Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, Items.DIAMOND_SWORD},
			{Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, Items.DIAMOND_AXE},
			{Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS, Items.NETHERITE_SHOVEL},
	};
	/** Por suporte: fundido? com enfeite? */
	private static final boolean[][] FLAGS = {{true, false}, {true, false}, {true, true}, {false, false}, {true, false}};
	private static final EquipmentSlot[] SLOTS = {
			EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			sp.getServer().runOnServer(FusedVisualClientGameTest::setUp);
			context.runOnClient(mc -> mc.options.hideGui = true);
			sp.getClientLevel().waitForChunksRender();
			context.waitTicks(20);
			log(context.takeScreenshot("tradeoff_ores_front"));

			sp.getServer().runCommand("tp @p 0.5 -60 8.5 180 10");
			context.waitTicks(20);
			log(context.takeScreenshot("tradeoff_ores_back"));

			sp.getServer().runCommand("tp @p 9.5 -60 4.0 90 10");
			context.waitTicks(20);
			log(context.takeScreenshot("tradeoff_ores_side"));

			sp.getServer().runCommand("tp @p 0.5 -60 1.6 0 15");
			context.waitTicks(20);
			log(context.takeScreenshot("tradeoff_ores_close"));

			context.runOnClient(mc -> mc.options.hideGui = false);
			sp.getServer().runOnServer(FusedVisualClientGameTest::giveTools);
			context.waitTicks(10);
			log(context.takeScreenshot("tradeoff_ores_hotbar"));
		}
	}

	private static void log(Path path) {
		System.out.println("[tradeoff_ores] captura: " + path.toAbsolutePath());
	}

	private static void setUp(MinecraftServer server) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "tp @p 0.5 -60 0.5 0 10");
		ServerLevel level = server.overworld();
		for (int i = 0; i < SETS.length; i++) {
			ArmorStand stand = EntityType.ARMOR_STAND.create(level, EntitySpawnReason.COMMAND);
			stand.setShowArms(true);
			stand.setNoBasePlate(true);
			stand.setNoGravity(true);
			stand.snapTo(-3.5 + i * 1.75 + 0.5, -60, 4.0, 180, 0);
			for (int s = 0; s < SLOTS.length; s++) {
				stand.setItemSlot(SLOTS[s], stack(server, SETS[i][s], FLAGS[i][0], FLAGS[i][1] && s < 4));
			}
			level.addFreshEntity(stand);
		}
	}

	private static void giveTools(MinecraftServer server) {
		ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
		List<Item> tools = List.of(Items.IRON_PICKAXE, Items.DIAMOND_PICKAXE, Items.NETHERITE_PICKAXE,
				Items.DIAMOND_AXE, Items.DIAMOND_SHOVEL, Items.DIAMOND_HOE, Items.DIAMOND_SWORD, Items.NETHERITE_SWORD);
		for (int i = 0; i < tools.size(); i++) {
			player.getInventory().setItem(i, stack(server, tools.get(i), true, false));
		}
		player.getInventory().setItem(8, new ItemStack(Items.DIAMOND_PICKAXE));
		player.getInventory().setSelectedSlot(1);
	}

	private static ItemStack stack(MinecraftServer server, Item item, boolean fused, boolean trim) {
		ItemStack stack = new ItemStack(item);
		if (fused) {
			stack.set(ModComponents.FUSION, new Fusion(OreType.CELERITA));
		}
		if (trim) {
			var registries = server.registryAccess();
			stack.set(DataComponents.TRIM, new ArmorTrim(
					registries.lookupOrThrow(Registries.TRIM_MATERIAL).getOrThrow(TrimMaterials.REDSTONE),
					registries.lookupOrThrow(Registries.TRIM_PATTERN).getOrThrow(TrimPatterns.SENTRY)));
		}
		return stack;
	}
}
