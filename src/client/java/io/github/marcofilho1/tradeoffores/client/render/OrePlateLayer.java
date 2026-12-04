package io.github.marcofilho1.tradeoffores.client.render;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * Camada das placas do minerio na armadura fundida. Desenha por cima da base e do enfeite
 * do jogo, com o mesmo tipo de render da armadura (armor_cutout_no_cull), para shaders como
 * o Iris tratarem a camada como armadura comum.
 */
public final class OrePlateLayer {
	/** Texturas que existem no pacote: minerio sem arte de placa nao desenha nada. */
	private static final Map<Identifier, Boolean> PRESENT = new ConcurrentHashMap<>();

	private OrePlateLayer() {}

	/** Textura da placa: tradeoff_ores:textures/entity/equipment/<camada>/plates_<minerio>.png. */
	public static Identifier texture(EquipmentClientInfo.LayerType layerType, String oreId) {
		return TradeoffOres.id("textures/entity/equipment/" + layerType.getSerializedName() + "/plates_" + oreId + ".png");
	}

	/**
	 * Chamado pelo mixin logo depois do enfeite do jogo. {@code order} deve vir depois da
	 * ordem usada pelo enfeite, para a placa ficar por cima.
	 */
	public static <S> void submit(
			EquipmentClientInfo.LayerType layerType,
			Model<? super S> model,
			S state,
			ItemStack itemStack,
			PoseStack poseStack,
			SubmitNodeCollector collector,
			int lightCoords,
			int outlineColor,
			int order) {
		if (layerType != EquipmentClientInfo.LayerType.HUMANOID
				&& layerType != EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS) {
			return;
		}
		Fusion fusion = itemStack.get(ModComponents.FUSION);
		if (fusion == null) {
			return;
		}
		Identifier texture = texture(layerType, fusion.ore().id());
		if (!PRESENT.computeIfAbsent(texture, OrePlateLayer::exists)) {
			return;
		}
		collector.order(order).submitModel(
				model, state, poseStack, RenderTypes.armorCutoutNoCull(texture),
				lightCoords, OverlayTexture.NO_OVERLAY, -1, null, outlineColor, null);
	}

	private static boolean exists(Identifier texture) {
		return Minecraft.getInstance().getResourceManager().getResource(texture).isPresent();
	}
}
