package io.github.marcofilho1.tradeoffores.mixin;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.effects.PlayerEffectState;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Beneficio do conjunto da Umbrita: o jogador nao emite os eventos de passo, queda, nado e respingo.
 * Todo evento de jogo do servidor passa por {@code ServerLevel.gameEvent(Holder, Vec3, Context)};
 * os outros eventos (abrir bau, colocar bloco, atacar) seguem normais.
 */
@Mixin(ServerLevel.class)
abstract class StepVibrationMixin {
	@Inject(method = "gameEvent(Lnet/minecraft/core/Holder;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V",
			at = @At("HEAD"), cancellable = true)
	private void tradeoffOres$silentSteps(Holder<GameEvent> event, Vec3 pos, GameEvent.Context context, CallbackInfo ci) {
		if (context.sourceEntity() instanceof Player player && isMovementSound(event)
				&& PlayerEffectState.fullSet(player).orElse(null) == OreType.UMBRITA) {
			ci.cancel();
		}
	}

	private static boolean isMovementSound(Holder<GameEvent> event) {
		return event.is(GameEvent.STEP) || event.is(GameEvent.HIT_GROUND)
				|| event.is(GameEvent.SWIM) || event.is(GameEvent.SPLASH);
	}
}
