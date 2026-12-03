package io.github.marcofilho1.tradeoffores.client;

import net.fabricmc.api.ClientModInitializer;

public class TradeoffOresClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		FusionTooltip.register();
	}
}
