package io.github.marcofilho1.tradeoffores.fusion;

import io.github.marcofilho1.tradeoffores.TradeoffOres;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModComponents {
	/** Persistente (salva no item) e sincronizado com o cliente. */
	public static final DataComponentType<Fusion> FUSION = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			TradeoffOres.id("fusion"),
			DataComponentType.<Fusion>builder()
					.persistent(Fusion.CODEC)
					.networkSynchronized(Fusion.STREAM_CODEC)
					.build());

	private ModComponents() {}

	/** Chamar na inicializacao do mod para forcar o registro. */
	public static void init() {}
}
