package io.github.marcofilho1.tradeoffores.mixin;

import io.github.marcofilho1.tradeoffores.effects.PlayerEffectState;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.ValueInput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ao carregar o jogador, o jogo corta a vida salva no maximo de entao, que ainda nao tem os
 * modificadores (temporarios) da armadura. Guarda a vida salva para o JOIN devolver.
 */
@Mixin(LivingEntity.class)
abstract class LivingEntityHealthLoadMixin {
	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void tradeoffOres$stashSavedHealth(ValueInput input, CallbackInfo ci) {
		if (!((Object) this instanceof ServerPlayer player)) {
			return;
		}
		float saved = input.getFloatOr("Health", player.getHealth());
		if (saved > player.getHealth()) {
			PlayerEffectState.stashLoadedHealth(player, saved);
		}
	}
}
