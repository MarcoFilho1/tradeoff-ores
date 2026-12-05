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
 * Conferencia visual (nao compara pixels): um suporte de armadura por minerio (bases ferro,
 * diamante e netherite alternadas, ferramenta fundida na mao), um conjunto de Celerita com
 * enfeite do jogo e um conjunto comum; depois, ferramentas fundidas dos 6 minerios na barra.
 * As capturas ficam em build/run/clientGameTest/screenshots.
 */
public class FusedVisualClientGameTest implements FabricClientGameTest {
	private static final Item[][] BASES = {
			{Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS},
			{Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS},
			{Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS},
	};
	/** Ferramenta na mao do suporte de cada minerio, na ordem de OreType. */
	private static final Item[] STAND_TOOLS = {Items.IRON_PICKAXE, Items.DIAMOND_HOE, Items.NETHERITE_AXE,
			Items.IRON_SHOVEL, Items.DIAMOND_SWORD, Items.NETHERITE_HOE};
	private static final EquipmentSlot[] ARMOR_SLOTS = {
			EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static final double SPACING = 1.75;
	private static final double FIRST_X = -6.5;

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			sp.getServer().runOnServer(FusedVisualClientGameTest::setUp);
			context.runOnClient(mc -> mc.options.hideGui = true);
			sp.getClientLevel().waitForChunksRender();
			context.waitTicks(20);
			log(context.takeScreenshot("tradeoff_ores_front"));

			// De perto, dois suportes por captura: os 6 minerios, depois enfeite + comum.
			int stands = OreType.values().length + 2;
			for (int i = 0; i < stands; i += 2) {
				double x = FIRST_X + (i + 0.5) * SPACING;
				sp.getServer().runCommand("tp @p " + x + " -60 1.6 0 15");
				context.waitTicks(20);
				log(context.takeScreenshot("tradeoff_ores_close_" + (i / 2)));
			}

			sp.getServer().runCommand("tp @p 0.5 -60 10.5 180 10");
			context.waitTicks(20);
			log(context.takeScreenshot("tradeoff_ores_back"));

			sp.getServer().runCommand("tp @p 11.5 -60 4.0 90 10");
			context.waitTicks(20);
			log(context.takeScreenshot("tradeoff_ores_side"));

			sp.getServer().runCommand("tp @p 0.5 -60 0.5 0 10");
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
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "tp @p 0.5 -60 -4.5 0 10");
		ServerLevel level = server.overworld();
		OreType[] ores = OreType.values();
		for (int i = 0; i < ores.length; i++) {
			addStand(server, level, i, BASES[i % BASES.length], STAND_TOOLS[i], ores[i], false);
		}
		addStand(server, level, ores.length, BASES[1], Items.DIAMOND_SWORD, OreType.CELERITA, true);
		addStand(server, level, ores.length + 1, BASES[1], Items.DIAMOND_AXE, null, false);
	}

	private static void addStand(MinecraftServer server, ServerLevel level, int index, Item[] armor, Item tool,
			OreType ore, boolean trim) {
		ArmorStand stand = EntityType.ARMOR_STAND.create(level, EntitySpawnReason.COMMAND);
		stand.setShowArms(true);
		stand.setNoBasePlate(true);
		stand.setNoGravity(true);
		stand.snapTo(FIRST_X + index * SPACING + 0.5, -60, 4.0, 180, 0);
		for (int s = 0; s < ARMOR_SLOTS.length; s++) {
			stand.setItemSlot(ARMOR_SLOTS[s], stack(server, armor[s], ore, trim));
		}
		stand.setItemSlot(EquipmentSlot.MAINHAND, stack(server, tool, ore, false));
		level.addFreshEntity(stand);
	}

	/** Barra: ferramentas fundidas dos 6 minerios (tres enxadas, uma por base) e uma comum. */
	private static void giveTools(MinecraftServer server) {
		ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
		List<ItemStack> stacks = List.of(
				stack(server, Items.IRON_PICKAXE, OreType.BRASITA, false),
				stack(server, Items.DIAMOND_AXE, OreType.VITALITA, false),
				stack(server, Items.NETHERITE_SHOVEL, OreType.PLUMINITA, false),
				stack(server, Items.IRON_HOE, OreType.CELERITA, false),
				stack(server, Items.DIAMOND_HOE, OreType.BRASITA, false),
				stack(server, Items.NETHERITE_HOE, OreType.VITALITA, false),
				stack(server, Items.DIAMOND_SWORD, OreType.ZEFIRITA, false),
				stack(server, Items.NETHERITE_SWORD, OreType.UMBRITA, false),
				new ItemStack(Items.DIAMOND_PICKAXE));
		for (int i = 0; i < stacks.size(); i++) {
			player.getInventory().setItem(i, stacks.get(i));
		}
		player.getInventory().setSelectedSlot(1);
	}

	private static ItemStack stack(MinecraftServer server, Item item, OreType ore, boolean trim) {
		ItemStack stack = new ItemStack(item);
		if (ore != null) {
			stack.set(ModComponents.FUSION, new Fusion(ore));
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
