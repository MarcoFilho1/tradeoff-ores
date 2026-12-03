package io.github.marcofilho1.tradeoffores;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;

public class TradeoffOres implements ModInitializer {
	public static final String MOD_ID = "tradeoff_ores";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
	}
}
