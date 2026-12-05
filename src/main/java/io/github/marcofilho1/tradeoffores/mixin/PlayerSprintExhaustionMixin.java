package io.github.marcofilho1.tradeoffores.mixin;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.effects.PlayerEffectState;

import net.minecraft.server.level.ServerPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Beneficio do conjunto da Zefirita: correr nao gasta fome. Zera so a taxa de exaustao do ramo de
 * corrida em {@code checkMovementStatistics} (a unica constante 0.1f do metodo); pular correndo
 * ({@code jumpFromGround}) continua gastando.
 */
@Mixin(ServerPlayer.class)
abstract class PlayerSprintExhaustionMixin {
	@ModifyConstant(method = "checkMovementStatistics", constant = @Constant(floatValue = 0.1f))
	private float tradeoffOres$noSprintExhaustion(float rate) {
		return PlayerEffectState.fullSet((ServerPlayer) (Object) this).orElse(null) == OreType.ZEFIRITA ? 0.0f : rate;
	}
}
