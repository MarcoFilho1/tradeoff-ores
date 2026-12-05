package io.github.marcofilho1.tradeoffores;

import io.github.marcofilho1.tradeoffores.effects.EquipmentEffects;
import io.github.marcofilho1.tradeoffores.effects.MiningMomentum;
import io.github.marcofilho1.tradeoffores.effects.PlayerEffectState;
import io.github.marcofilho1.tradeoffores.effects.SetPerks;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;
import io.github.marcofilho1.tradeoffores.fusion.ModRecipes;
import io.github.marcofilho1.tradeoffores.registry.ModBlocks;
import io.github.marcofilho1.tradeoffores.registry.ModItems;
import io.github.marcofilho1.tradeoffores.tools.BrasitaToolBehaviors;
import io.github.marcofilho1.tradeoffores.tools.PluminitaToolBehaviors;
import io.github.marcofilho1.tradeoffores.tools.UmbritaToolBehaviors;
import io.github.marcofilho1.tradeoffores.tools.VitalitaToolBehaviors;
import io.github.marcofilho1.tradeoffores.tools.CeleritaToolBehaviors;
import io.github.marcofilho1.tradeoffores.worldgen.ModOreFeatures;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import net.minecraft.world.item.CreativeModeTabs;

public class TradeoffOres implements ModInitializer {
	public static final String MOD_ID = "tradeoff_ores";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModBlocks.init();
		ModItems.init();
		ModComponents.init();
		ModRecipes.init();
		ModOreFeatures.init();
		PlayerEffectState.init();
		EquipmentEffects.init();
		MiningMomentum.init();
		SetPerks.init();
		CeleritaToolBehaviors.init();
		BrasitaToolBehaviors.init();
		VitalitaToolBehaviors.init();
		PluminitaToolBehaviors.init();
		UmbritaToolBehaviors.init();

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output ->
				ModItems.all().forEach(output::accept));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(output ->
				ModBlocks.oreBlocks().values().forEach(output::accept));
	}
}
