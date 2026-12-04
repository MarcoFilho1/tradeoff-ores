package io.github.marcofilho1.tradeoffores.effects;

import java.util.ArrayList;
import java.util.HashMap;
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

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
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
	/** Atributos que algum perfil usa; os perfis sao fixos, entao a lista e feita uma vez. */
	private static final Set<String> USED_ATTRIBUTE_IDS = usedAttributeIds();

	private record Wanted(Holder<Attribute> attribute, AttributeModifier modifier) {}

	private EquipmentEffects() {}

	public static void init() {
		ServerEntityEvents.EQUIPMENT_CHANGE.register((entity, slot, from, to) -> {
			if (entity instanceof ServerPlayer player) {
				recompute(player);
			}
		});
		ServerPlayerEvents.AFTER_RESPAWN.register(EquipmentEffects::onRespawn);
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> onJoin(handler.getPlayer()));
	}

	/**
	 * Ao entrar, o jogo ja leu a vida salva sem os modificadores (temporarios) e cortou no maximo
	 * comum. Depois de refazer os modificadores, devolve a vida salva.
	 */
	public static void onJoin(ServerPlayer player) {
		recompute(player);
		PlayerEffectState.restoreLoadedHealth(player);
	}

	/**
	 * Voltando vivo do End, restoreFrom copia a vida antes dos modificadores voltarem e corta no
	 * maximo comum. Depois de refazer os modificadores, copia a vida de novo.
	 */
	public static void onRespawn(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
		recompute(newPlayer);
		if (alive) {
			newPlayer.setHealth(oldPlayer.getHealth());
		}
	}

	/**
	 * Compara o que o equipamento atual pede com o que o jogador tem: tira so os modificadores do
	 * mod que sairam e poe ou atualiza os outros. Assim um modificador que continua (ex.: vida extra
	 * da Vitalita) nunca sai, e trocar o item da mao nao mexe na armadura.
	 */
	public static void recompute(ServerPlayer player) {
		List<WornPiece> worn = wornPieces(player);
		Optional<OreType> fullSet = EffectMath.fullSet(worn);
		if (fullSet.orElse(null) != OreType.CELERITA) {
			MiningMomentum.reset(player);
		}
		PlayerEffectState.set(player, EffectMath.armorSpecials(worn), fullSet);
		SetPerks.apply(player, PlayerEffectState.fullSet(player));

		Map<Identifier, Wanted> wanted = new HashMap<>();
		collect(wanted, "armor", EffectMath.armorModifiers(worn));
		ItemStack hand = player.getItemBySlot(EquipmentSlot.MAINHAND);
		Optional<Fusion> fusion = fusionOf(hand);
		if (fusion.isPresent()) {
			var kind = FusionTargets.toolKind(hand.getItem());
			var tier = FusionTargets.tier(hand.getItem());
			if (kind.isPresent() && tier.isPresent()) {
				collect(wanted, "tool", EffectMath.toolModifiers(kind.get(), fusion.get().ore(), tier.get()));
			}
		}
		removeStale(player, wanted);
		for (Wanted w : wanted.values()) {
			AttributeInstance instance = player.getAttribute(w.attribute());
			if (instance != null && !w.modifier().equals(instance.getModifier(w.modifier().id()))) {
				instance.addOrUpdateTransientModifier(w.modifier());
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

	private static void collect(Map<Identifier, Wanted> wanted, String group, Map<AttrKey, Double> modifiers) {
		modifiers.forEach((key, amount) -> AttributeIds.holder(key.attributeId()).ifPresent(holder -> {
			Identifier id = AttributeIds.modifierId(group, key.attributeId(), key.op());
			wanted.put(id, new Wanted(holder, new AttributeModifier(id, amount, AttributeIds.operation(key.op()))));
		}));
	}

	/** Tira os modificadores do mod que o equipamento atual nao pede mais. */
	private static void removeStale(ServerPlayer player, Map<Identifier, Wanted> wanted) {
		for (String attributeId : USED_ATTRIBUTE_IDS) {
			AttributeIds.holder(attributeId).ifPresent(holder -> {
				AttributeInstance instance = player.getAttribute(holder);
				if (instance == null) {
					return;
				}
				for (AttributeModifier modifier : List.copyOf(instance.getModifiers())) {
					String id = modifier.id().toString();
					// "set/" guarda os beneficios de conjunto; quem cuida deles e MiningMomentum (e os proximos).
					if (id.startsWith(NAMESPACE_PREFIX) && !id.startsWith(NAMESPACE_PREFIX + AttributeIds.SET_PREFIX)
							&& !wanted.containsKey(modifier.id())) {
						instance.removeModifier(modifier.id());
					}
				}
			});
		}
	}

	private static Set<String> usedAttributeIds() {
		Set<String> ids = new LinkedHashSet<>();
		for (OreType ore : OreType.values()) {
			OreProfiles.of(ore).ifPresent(p -> collectIds(p, ids));
		}
		return ids;
	}

	private static void collectIds(OreProfile p, Set<String> ids) {
		p.armorBenefitCap().forEach(s -> ids.add(s.attributeId()));
		p.armorCostCap().forEach(s -> ids.add(s.attributeId()));
		p.toolBenefit().values().forEach(l -> l.forEach((AttrSpec s) -> ids.add(s.attributeId())));
		p.toolCost().values().forEach(l -> l.forEach((AttrSpec s) -> ids.add(s.attributeId())));
	}
}
