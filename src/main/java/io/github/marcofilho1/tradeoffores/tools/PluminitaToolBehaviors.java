package io.github.marcofilho1.tradeoffores.tools;

import io.github.marcofilho1.tradeoffores.core.BaseTier;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.core.ToolKind;
import io.github.marcofilho1.tradeoffores.core.ToolNumbers;
import io.github.marcofilho1.tradeoffores.fusion.FusionTargets;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;

/**
 * Comportamentos das ferramentas da Pluminita que nao sao atributos:
 * <ul>
 *   <li>picareta e machado: fora do chao o jogo divide a velocidade de cavar por 5; com a ferramenta
 *       fundida na mao principal divide por {@link ToolNumbers#airMiningDivisor} (via
 *       {@code PlayerDestroySpeedMixin});
 *   <li>pa: Shift + clique direito, no ar ou num bloco, joga o jogador para cima. Num bloco a pa nao
 *       faz caminho (nem em recarga). Soma {@link #LAUNCH_VELOCITY} a velocidade vertical conhecida (so a que sobe; queda conta como 0), zera a
 *       distancia de queda, gasta {@link #LAUNCH_DURABILITY} de durabilidade e poe a pa em recarga por
 *       {@link ToolNumbers#launchCooldownTicks};
 *   <li>espada: regra de dano em {@code DamageRules}, aplicada por {@code PlayerAttackDamageMixin}.
 * </ul>
 * O lancamento acontece so no servidor; o cliente so aceita o uso (balanca a mao e manda o pacote).
 * A velocidade nova vai para o cliente por {@code hurtMarked}, como no empurrao de um golpe.
 */
public final class PluminitaToolBehaviors {
	/** Velocidade vertical somada pela pa (a do pulo do jogo). */
	static final double LAUNCH_VELOCITY = 0.42;
	/** Durabilidade gasta por lancamento. */
	static final int LAUNCH_DURABILITY = 2;

	private PluminitaToolBehaviors() {}

	public static void init() {
		UseItemCallback.EVENT.register((player, level, hand) -> tryLaunch(player, level, hand));
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> tryLaunch(player, level, hand));
	}

	/**
	 * Divisor da velocidade de cavar fora do chao: {@code vanilla} (5), ou
	 * {@link ToolNumbers#airMiningDivisor} com picareta ou machado da Pluminita na mao principal.
	 */
	public static float airMiningDivisor(Player player, float vanilla) {
		ItemStack tool = player.getMainHandItem();
		ToolKind kind = AreaBreaking.fusedToolKind(tool, OreType.PLUMINITA).orElse(null);
		if (kind != ToolKind.PICKAXE && kind != ToolKind.AXE) {
			return vanilla;
		}
		return (float) ToolNumbers.airMiningDivisor(FusionTargets.tier(tool.getItem()).orElseThrow());
	}

	private static InteractionResult tryLaunch(Player player, Level level, InteractionHand hand) {
		ItemStack shovel = player.getItemInHand(hand);
		if (hand != InteractionHand.MAIN_HAND || !player.isShiftKeyDown() || player.isSpectator()
				|| AreaBreaking.fusedToolKind(shovel, OreType.PLUMINITA).orElse(null) != ToolKind.SHOVEL) {
			return InteractionResult.PASS;
		}
		// Em recarga o uso falha: num bloco a pa tambem nao faz caminho.
		if (player.getCooldowns().isOnCooldown(shovel)) {
			return InteractionResult.FAIL;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		BaseTier tier = FusionTargets.tier(shovel.getItem()).orElseThrow();
		// No servidor getDeltaMovement nao e a velocidade real do jogador; a que o cliente mandou e a conhecida.
		Vec3 motion = player instanceof ServerPlayer serverPlayer ? serverPlayer.getKnownMovement() : player.getDeltaMovement();
		player.setDeltaMovement(motion.x, Math.max(motion.y, 0.0) + LAUNCH_VELOCITY, motion.z);
		player.hurtMarked = true;
		player.resetFallDistance();
		player.getCooldowns().addCooldown(shovel, ToolNumbers.launchCooldownTicks(tier));
		shovel.hurtAndBreak(LAUNCH_DURABILITY, player, EquipmentSlot.MAINHAND);
		return InteractionResult.SUCCESS_SERVER;
	}
}
