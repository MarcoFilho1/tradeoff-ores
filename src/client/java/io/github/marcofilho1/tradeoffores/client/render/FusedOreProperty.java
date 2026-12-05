package io.github.marcofilho1.tradeoffores.client.render;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Propriedade de selecao {@code tradeoff_ores:fused_ore} para as definicoes de modelo
 * de item: o minerio fundido na peca (ex.: "celerita"), ou nada sem fusao.
 */
public record FusedOreProperty() implements SelectItemModelProperty<OreType> {
	public static final SelectItemModelProperty.Type<FusedOreProperty, OreType> TYPE =
			SelectItemModelProperty.Type.create(MapCodec.unit(new FusedOreProperty()), Fusion.ORE_CODEC);

	private static boolean registered;

	/** Registra o tipo (uma vez); chamado na inicializacao do cliente e no datagen. */
	public static synchronized void register() {
		if (!registered) {
			SelectItemModelProperties.ID_MAPPER.put(TradeoffOres.id("fused_ore"), TYPE);
			registered = true;
		}
	}

	@Override
	public @Nullable OreType get(ItemStack itemStack, @Nullable ClientLevel level, @Nullable LivingEntity owner,
			int seed, ItemDisplayContext displayContext) {
		Fusion fusion = itemStack.get(ModComponents.FUSION);
		return fusion == null ? null : fusion.ore();
	}

	@Override
	public Codec<OreType> valueCodec() {
		return Fusion.ORE_CODEC;
	}

	@Override
	public SelectItemModelProperty.Type<FusedOreProperty, OreType> type() {
		return TYPE;
	}
}
