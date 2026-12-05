package io.github.marcofilho1.tradeoffores.mixin;

import io.github.marcofilho1.tradeoffores.tools.PluminitaToolBehaviors;

import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Picareta e machado da Pluminita cavam no ar com menos lentidao. Na 26.1.2,
 * {@code Player.getDestroySpeed} termina com {@code if (!onGround()) speed /= 5.0f}; o 5.0f e a unica
 * constante 5 do metodo. Nao ha atributo para essa divisao. Roda no cliente e no servidor, que
 * calculam o progresso da quebra cada um.
 */
@Mixin(Player.class)
abstract class PlayerDestroySpeedMixin {
	@ModifyConstant(method = "getDestroySpeed", constant = @Constant(floatValue = 5.0f))
	private float tradeoffOres$pluminitaAirMining(float divisor) {
		return PluminitaToolBehaviors.airMiningDivisor((Player) (Object) this, divisor);
	}
}
