package io.github.marcofilho1.tradeoffores.client;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.client.render.FusedOreProperty;
import io.github.marcofilho1.tradeoffores.client.render.OrePlateLayer;

import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.reloader.SimpleReloadListener;

public class TradeoffOresClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		FusionTooltip.register();
		FusedOreProperty.register();
		// Um pacote de recursos novo pode trazer ou tirar texturas de placa.
		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(TradeoffOres.id("plate_cache"),
				new SimpleReloadListener<Void>() {
					@Override
					protected Void prepare(PreparableReloadListener.SharedState state) {
						return null;
					}

					@Override
					protected void apply(Void prepared, PreparableReloadListener.SharedState state) {
						OrePlateLayer.clearCache();
					}
				});
	}
}
