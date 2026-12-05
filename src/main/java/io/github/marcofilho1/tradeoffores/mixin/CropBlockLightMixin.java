package io.github.marcofilho1.tradeoffores.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import io.github.marcofilho1.tradeoffores.tools.UmbritaToolBehaviors;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Enxada da Umbrita: na 26.1.2, {@code CropBlock.randomTick} so tenta crescer quando
 * {@code level.getRawBrightness(pos, 0) >= 9}. Este mixin troca so o valor dessa leitura (veja
 * {@link UmbritaToolBehaviors#cropLight}); idade, velocidade e sorteio de crescimento seguem os do jogo.
 */
@Mixin(CropBlock.class)
abstract class CropBlockLightMixin {
	@ModifyExpressionValue(method = "randomTick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerLevel;getRawBrightness(Lnet/minecraft/core/BlockPos;I)I"))
	private int tradeoffOres$darkGrowth(int rawBrightness, BlockState state, ServerLevel level, BlockPos pos,
			RandomSource random) {
		return UmbritaToolBehaviors.cropLight(level, pos, rawBrightness);
	}
}
