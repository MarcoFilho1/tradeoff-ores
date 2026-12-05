package io.github.marcofilho1.tradeoffores.gametest.mixin;

import io.github.marcofilho1.tradeoffores.gametest.SpawnProtectionTestState;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** So para teste: o servidor de gametest devolve sempre falso; aqui o teste liga a protecao por jogador. */
@Mixin(MinecraftServer.class)
abstract class SpawnProtectionTestMixin {
	@Inject(method = "isUnderSpawnProtection", at = @At("HEAD"), cancellable = true)
	private void tradeoffOresTest$protect(ServerLevel level, BlockPos pos, Player player,
			CallbackInfoReturnable<Boolean> cir) {
		if (SpawnProtectionTestState.isProtected(player.getUUID(), pos)) {
			cir.setReturnValue(true);
		}
	}
}
