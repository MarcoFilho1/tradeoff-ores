package io.github.marcofilho1.tradeoffores.mixin;

import io.github.marcofilho1.tradeoffores.tools.BrasitaToolBehaviors;

import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Machado da Brasita: multiplica os segundos em que o golpe desliga o escudo do alvo. Na 26.1.2 o
 * jogo le esse tempo em {@code LivingEntity.getSecondsToDisableBlocking} (componente {@code weapon}
 * do item do atacante) e passa para {@code BlocksAttacks.disable} quando o alvo bloqueia. Nao ha
 * atributo nem evento para isso.
 */
@Mixin(LivingEntity.class)
abstract class ShieldDisableMixin {
	@Inject(method = "getSecondsToDisableBlocking", at = @At("RETURN"), cancellable = true)
	private void tradeoffOres$brasitaAxe(CallbackInfoReturnable<Float> cir) {
		float seconds = cir.getReturnValueF();
		if (seconds > 0.0f) {
			cir.setReturnValue((float) (seconds * BrasitaToolBehaviors.shieldDisableMultiplier((LivingEntity) (Object) this)));
		}
	}
}
