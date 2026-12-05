package io.github.marcofilho1.tradeoffores.mixin;

import io.github.marcofilho1.tradeoffores.tools.CeleritaToolBehaviors;
import io.github.marcofilho1.tradeoffores.tools.VitalitaToolBehaviors;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.context.UseOnContext;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Depois de arar o bloco clicado: a enxada da Celerita ara a area em volta; a da Vitalita faz as plantacoes crescerem. */
@Mixin(HoeItem.class)
abstract class HoeItemMixin {
	@Inject(method = "useOn", at = @At("RETURN"))
	private void tradeoffOres$onTill(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
		if (cir.getReturnValue() instanceof InteractionResult.Success) {
			CeleritaToolBehaviors.afterHoeTill((HoeItem) (Object) this, context);
			VitalitaToolBehaviors.afterHoeTill((HoeItem) (Object) this, context);
		}
	}
}
