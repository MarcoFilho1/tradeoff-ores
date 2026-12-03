package io.github.marcofilho1.tradeoffores.client;

import io.github.marcofilho1.tradeoffores.client.render.FusedOreProperty;

import net.fabricmc.api.ClientModInitializer;

public class TradeoffOresClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		FusionTooltip.register();
		FusedOreProperty.register();
	}
}
