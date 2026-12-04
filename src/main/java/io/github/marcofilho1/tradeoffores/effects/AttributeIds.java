package io.github.marcofilho1.tradeoffores.effects;

import java.util.Locale;
import java.util.Optional;

import io.github.marcofilho1.tradeoffores.core.AttrOp;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/** Traduz os ids do nucleo puro (sem namespace) para atributos e operacoes do jogo. */
public final class AttributeIds {
	/** Os modificadores de conjunto ficam fora da limpeza que EquipmentEffects faz a cada troca de equipamento. */
	public static final String SET_PREFIX = "set/";

	private AttributeIds() {}

	public static Optional<Holder.Reference<Attribute>> holder(String attributeId) {
		return BuiltInRegistries.ATTRIBUTE.get(Identifier.withDefaultNamespace(attributeId));
	}

	public static AttributeModifier.Operation operation(AttrOp op) {
		return switch (op) {
			case ADD_VALUE -> AttributeModifier.Operation.ADD_VALUE;
			case ADD_MULTIPLIED_BASE -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
			case ADD_MULTIPLIED_TOTAL -> AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
		};
	}

	/** Ex.: tradeoff_ores:armor/block_break_speed/add_multiplied_base. */
	public static Identifier modifierId(String group, String attributeId, AttrOp op) {
		return Identifier.fromNamespaceAndPath("tradeoff_ores", group + "/" + attributeId + "/" + op.name().toLowerCase(Locale.ROOT));
	}

	/** Modificador de beneficio de conjunto, ex.: tradeoff_ores:set/celerita_momentum. */
	public static Identifier setModifierId(String name) {
		return Identifier.fromNamespaceAndPath("tradeoff_ores", SET_PREFIX + name);
	}
}
