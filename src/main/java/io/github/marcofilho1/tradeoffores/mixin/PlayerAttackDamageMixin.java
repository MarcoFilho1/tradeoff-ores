package io.github.marcofilho1.tradeoffores.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.marcofilho1.tradeoffores.core.AttackContext;
import io.github.marcofilho1.tradeoffores.core.DamageRules;
import io.github.marcofilho1.tradeoffores.core.ToolKind;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.FusionTargets;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Regras de dano das ferramentas fundidas ({@link DamageRules}) no golpe corpo a corpo do jogador.
 * Na 26.1.2, {@code Player.attack} soma o dano base, o encantamento e o critico (×1,5) e passa o
 * total para {@code target.hurtOrSimulate}, uma vez por golpe; o multiplicador entra nesse total.
 * Flechas e outros projeteis nao passam por {@code Player.attack} e ficam iguais. O golpe em area
 * da espada ({@code doSweepAttack}) usa o dano base sem o multiplicador. O ataque giratorio do
 * tridente com Correnteza ({@code isAutoSpinAttack}) tambem fica sem o multiplicador.
 */
@Mixin(Player.class)
abstract class PlayerAttackDamageMixin {
	@WrapOperation(method = "attack", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
	private boolean tradeoffOres$fusedMeleeDamage(Entity target, DamageSource source, float damage,
			Operation<Boolean> original) {
		return original.call(target, source, (float) (damage * multiplier((Player) (Object) this, target)));
	}

	private static double multiplier(Player attacker, Entity target) {
		if (attacker.isAutoSpinAttack()) {
			return 1.0;
		}
		ItemStack weapon = attacker.getMainHandItem();
		Fusion fusion = weapon.get(ModComponents.FUSION);
		if (fusion == null) {
			return 1.0;
		}
		ToolKind kind = FusionTargets.toolKind(weapon.getItem()).orElse(null);
		if (kind == null) {
			return 1.0;
		}
		AttackContext context = new AttackContext(airborne(attacker), fromBehind(attacker, target));
		return DamageRules.multiplier(fusion.ore(), kind, FusionTargets.tier(weapon.getItem()).orElseThrow(), context);
	}

	/**
	 * O atacante esta atras do alvo: no plano horizontal, o angulo entre o olhar do alvo (rotacao da
	 * cabeca) e a direcao do alvo ao atacante passa de 90°, ou seja, o produto escalar fica negativo.
	 * Alvo que nao e criatura viva (barco, suporte de armadura...) nunca conta como pelas costas.
	 */
	private static boolean fromBehind(Player attacker, Entity target) {
		if (!(target instanceof LivingEntity living)) {
			return false;
		}
		Vec3 look = Vec3.directionFromRotation(0.0f, living.getYHeadRot());
		Vec3 toAttacker = attacker.position().subtract(living.position());
		return look.x * toAttacker.x + look.z * toAttacker.z < 0.0;
	}

	/** As condicoes de {@code Player.canCriticalAttack} que dependem do atacante, medidas antes do golpe. */
	private static boolean airborne(Player attacker) {
		return attacker.fallDistance > 0.0 && !attacker.onGround() && !attacker.onClimbable() && !attacker.isInWater()
				&& !attacker.isMobilityRestricted() && !attacker.isPassenger();
	}
}
