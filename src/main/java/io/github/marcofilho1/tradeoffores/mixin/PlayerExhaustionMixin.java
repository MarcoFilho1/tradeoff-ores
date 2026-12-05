package io.github.marcofilho1.tradeoffores.mixin;

import io.github.marcofilho1.tradeoffores.core.SpecialSpec;
import io.github.marcofilho1.tradeoffores.effects.PlayerEffectState;

import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Custo da Vitalita: a armadura multiplica a exaustao (fome) por 1 + efeito "exhaustion". */
@Mixin(Player.class)
abstract class PlayerExhaustionMixin {
	@ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
	private float tradeoffOres$scaleExhaustion(float amount) {
		double extra = PlayerEffectState.special((Player) (Object) this, SpecialSpec.EXHAUSTION);
		return extra == 0.0 ? amount : (float) (amount * (1.0 + extra));
	}
}
