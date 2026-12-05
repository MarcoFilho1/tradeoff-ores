package io.github.marcofilho1.tradeoffores.mixin;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.effects.PlayerEffectState;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Beneficio do conjunto da Pluminita: cair na terra arada nao a vira em terra. O dano de queda segue normal. */
@Mixin(FarmlandBlock.class)
abstract class FarmBlockMixin {
	@Redirect(method = "fallOn", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/FarmlandBlock;turnToDirt(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"))
	private void tradeoffOres$keepFarmland(Entity entity, BlockState state, Level level, BlockPos pos) {
		if (entity instanceof Player player && PlayerEffectState.fullSet(player).orElse(null) == OreType.PLUMINITA) {
			return;
		}
		FarmlandBlock.turnToDirt(entity, state, level, pos);
	}
}
