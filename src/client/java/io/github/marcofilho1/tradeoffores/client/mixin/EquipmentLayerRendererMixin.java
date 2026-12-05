package io.github.marcofilho1.tradeoffores.client.mixin;

import io.github.marcofilho1.tradeoffores.client.render.OrePlateLayer;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;

import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;

/**
 * Placas do minerio por cima da armadura. O ponto e o GETSTATIC de
 * DataComponents.TRIM (a leitura do enfeite, unica no metodo), depois das camadas da base: nesse ponto nextOrder e a ordem
 * que o enfeite vai usar, entao a placa usa nextOrder + 1 e fica por cima dos dois.
 */
@Mixin(EquipmentLayerRenderer.class)
abstract class EquipmentLayerRendererMixin {
	@Inject(
			require = 1,
			method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;"
					+ "Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;"
					+ "Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;"
					+ "Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
			at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
					target = "Lnet/minecraft/core/component/DataComponents;TRIM:Lnet/minecraft/core/component/DataComponentType;"))
	private <S> void tradeoffOres$submitOrePlates(
			EquipmentClientInfo.LayerType layerType,
			ResourceKey<EquipmentAsset> equipmentAssetId,
			Model<? super S> model,
			S state,
			ItemStack itemStack,
			PoseStack poseStack,
			SubmitNodeCollector submitNodeCollector,
			int lightCoords,
			@Nullable Identifier playerTextureOverride,
			int outlineColor,
			int order,
			CallbackInfo ci,
			@Local(name = "nextOrder") int nextOrder) {
		OrePlateLayer.submit(layerType, model, state, itemStack, poseStack, submitNodeCollector,
				lightCoords, outlineColor, nextOrder + 1);
	}
}
