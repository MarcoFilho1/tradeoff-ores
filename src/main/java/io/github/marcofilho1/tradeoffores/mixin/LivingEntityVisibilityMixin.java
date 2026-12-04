package io.github.marcofilho1.tradeoffores.mixin;

import io.github.marcofilho1.tradeoffores.core.SpecialSpec;
import io.github.marcofilho1.tradeoffores.effects.PlayerEffectState;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Beneficio da Umbrita: mobs enxergam o jogador menos, ×(1 − efeito "detection"). */
@Mixin(LivingEntity.class)
abstract class LivingEntityVisibilityMixin {
	@Inject(method = "getVisibilityPercent", at = @At("RETURN"), cancellable = true)
	private void tradeoffOres$hideFromMobs(@Nullable Entity looker, CallbackInfoReturnable<Double> cir) {
		if (!(looker instanceof Mob) || !((Object) this instanceof Player player)) {
			return;
		}
		double detection = PlayerEffectState.special(player, SpecialSpec.DETECTION);
		if (detection != 0.0) {
			cir.setReturnValue(cir.getReturnValueD() * (1.0 - detection));
		}
	}
}
