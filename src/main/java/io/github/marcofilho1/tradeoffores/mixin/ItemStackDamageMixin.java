package io.github.marcofilho1.tradeoffores.mixin;

import io.github.marcofilho1.tradeoffores.core.DurabilityScaling;
import io.github.marcofilho1.tradeoffores.core.ToolKind;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.FusionTargets;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ferramenta fundida gasta mais durabilidade (Celerita: picareta ×2, enxada ×3). O multiplicador
 * entra no fim de {@code processDurabilityChange}, depois do Inquebravel e do modo criativo: o
 * dano que ja virou 0 continua 0.
 */
@Mixin(ItemStack.class)
abstract class ItemStackDamageMixin {
	@Inject(method = "processDurabilityChange", at = @At("RETURN"), cancellable = true)
	private void tradeoffOres$scaleDurability(int amount, ServerLevel level, @Nullable ServerPlayer player,
			CallbackInfoReturnable<Integer> cir) {
		int damage = cir.getReturnValueI();
		if (damage <= 0) {
			return;
		}
		ItemStack self = (ItemStack) (Object) this;
		Fusion fusion = self.get(ModComponents.FUSION);
		if (fusion == null) {
			return;
		}
		ToolKind kind = FusionTargets.toolKind(self.getItem()).orElse(null);
		if (kind == null) {
			return;
		}
		double multiplier = DurabilityScaling.multiplier(fusion.ore(), kind);
		if (multiplier != 1.0) {
			cir.setReturnValue(DurabilityScaling.scale(damage, multiplier, level.getRandom()::nextDouble));
		}
	}
}
