package io.github.marcofilho1.tradeoffores.effects;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import io.github.marcofilho1.tradeoffores.core.AttrKey;
import io.github.marcofilho1.tradeoffores.core.AttrSpec;
import io.github.marcofilho1.tradeoffores.core.EffectMath;
import io.github.marcofilho1.tradeoffores.core.OreProfile;
import io.github.marcofilho1.tradeoffores.core.OreProfiles;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.core.WornPiece;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.FusionTargets;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

/** Aplica no jogador os modificadores (temporarios) das pecas fundidas que ele veste ou segura. */
public final class EquipmentEffects {
	private static final String NAMESPACE_PREFIX = "tradeoff_ores:";
	private static final EquipmentSlot[] ARMOR_SLOTS =
			{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	private EquipmentEffects() {}

	public static void init() {
		ServerEntityEvents.EQUIPMENT_CHANGE.register((entity, slot, from, to) -> {
			if (entity instanceof ServerPlayer player) {
				recompute(player);
			}
		});
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> recompute(newPlayer));
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> recompute(handler.getPlayer()));
	}

	/** Remove todos os modificadores do mod e aplica os que o equipamento atual pede. */
	public static void recompute(ServerPlayer player) {
		clear(player);
		if (activeFullSet(player).orElse(null) != OreType.CELERITA) {
			MiningMomentum.reset(player);
		}
		apply(player, "armor", EffectMath.armorModifiers(wornPieces(player)));
		ItemStack hand = player.getItemBySlot(EquipmentSlot.MAINHAND);
		Optional<Fusion> fusion = fusionOf(hand);
		if (fusion.isPresent()) {
			var kind = FusionTargets.toolKind(hand.getItem());
			var tier = FusionTargets.tier(hand.getItem());
			if (kind.isPresent() && tier.isPresent()) {
				apply(player, "tool", EffectMath.toolModifiers(kind.get(), fusion.get().ore(), tier.get()));
			}
		}
	}

	/** Minerio do conjunto completo de armadura fundida, se houver. */
	public static Optional<OreType> activeFullSet(ServerPlayer player) {
		return EffectMath.fullSet(wornPieces(player));
	}

	private static Optional<Fusion> fusionOf(ItemStack stack) {
		return stack.isEmpty() ? Optional.empty() : Optional.ofNullable(stack.get(ModComponents.FUSION));
	}

	private static List<WornPiece> wornPieces(ServerPlayer player) {
		List<WornPiece> worn = new ArrayList<>();
		for (EquipmentSlot slot : ARMOR_SLOTS) {
			ItemStack stack = player.getItemBySlot(slot);
			Optional<Fusion> fusion = fusionOf(stack);
			if (fusion.isEmpty()) {
				continue;
			}
			var piece = FusionTargets.armorPiece(stack.getItem());
			var tier = FusionTargets.tier(stack.getItem());
			if (piece.isPresent() && tier.isPresent()) {
				worn.add(new WornPiece(piece.get(), fusion.get().ore(), tier.get()));
			}
		}
		return worn;
	}

	private static void apply(ServerPlayer player, String group, Map<AttrKey, Double> modifiers) {
		modifiers.forEach((key, amount) -> AttributeIds.holder(key.attributeId()).ifPresent(holder -> {
			AttributeInstance instance = player.getAttribute(holder);
			if (instance != null) {
				instance.addOrUpdateTransientModifier(new AttributeModifier(
						AttributeIds.modifierId(group, key.attributeId(), key.op()), amount, AttributeIds.operation(key.op())));
			}
		}));
	}

	private static void clear(ServerPlayer player) {
		for (String attributeId : usedAttributeIds()) {
			AttributeIds.holder(attributeId).ifPresent(holder -> {
				AttributeInstance instance = player.getAttribute(holder);
				if (instance == null) {
					return;
				}
				for (AttributeModifier modifier : List.copyOf(instance.getModifiers())) {
					String id = modifier.id().toString();
					// "set/" guarda o embalo de mineracao; quem cuida dele e MiningMomentum.
					if (id.startsWith(NAMESPACE_PREFIX) && !id.startsWith(NAMESPACE_PREFIX + AttributeIds.SET_PREFIX)) {
						instance.removeModifier(modifier.id());
					}
				}
			});
		}
	}

	private static Set<String> usedAttributeIds() {
		Set<String> ids = new LinkedHashSet<>();
		for (OreType ore : OreType.values()) {
			OreProfiles.of(ore).ifPresent(p -> collect(p, ids));
		}
		return ids;
	}

	private static void collect(OreProfile p, Set<String> ids) {
		p.armorBenefitCap().forEach(s -> ids.add(s.attributeId()));
		p.armorCostCap().forEach(s -> ids.add(s.attributeId()));
		p.toolBenefit().values().forEach(l -> l.forEach((AttrSpec s) -> ids.add(s.attributeId())));
		p.toolCost().values().forEach(l -> l.forEach((AttrSpec s) -> ids.add(s.attributeId())));
	}
}
