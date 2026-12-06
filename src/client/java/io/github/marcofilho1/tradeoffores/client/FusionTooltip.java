package io.github.marcofilho1.tradeoffores.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import io.github.marcofilho1.tradeoffores.core.ArmorPiece;
import io.github.marcofilho1.tradeoffores.core.BaseTier;
import io.github.marcofilho1.tradeoffores.core.EffectLine;
import io.github.marcofilho1.tradeoffores.core.EffectMath;
import io.github.marcofilho1.tradeoffores.core.EffectText;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.core.ToolKind;
import io.github.marcofilho1.tradeoffores.core.WornPiece;
import io.github.marcofilho1.tradeoffores.fusion.Fusion;
import io.github.marcofilho1.tradeoffores.fusion.FusionTargets;
import io.github.marcofilho1.tradeoffores.fusion.ModComponents;
import io.github.marcofilho1.tradeoffores.registry.NextStepHints;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;

/** Dica de proximo passo dos itens intermediarios e dica das pecas fundidas: minerio, forca da base, beneficios (verde), custos (vermelho) e bonus do conjunto. */
public final class FusionTooltip {
	private static final EquipmentSlot[] ARMOR_SLOTS =
			{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	private FusionTooltip() {}

	public static void register() {
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> append(stack, lines));
	}

	private static void append(ItemStack stack, List<Component> out) {
		NextStepHints.line(stack).ifPresent(out::add);
		Fusion fusion = stack.get(ModComponents.FUSION);
		if (fusion == null) {
			return;
		}
		Optional<BaseTier> tier = FusionTargets.tier(stack.getItem());
		if (tier.isEmpty()) {
			return;
		}
		Optional<ArmorPiece> piece = FusionTargets.armorPiece(stack.getItem());
		Optional<ToolKind> tool = FusionTargets.toolKind(stack.getItem());
		OreType ore = fusion.ore();

		out.add(Component.translatable("tradeoff_ores.ore." + ore.id()).withColor(ore.color()));
		out.add(Component.translatable("tradeoff_ores.tooltip.strength", EffectText.percent(tier.get().strength()))
				.withStyle(ChatFormatting.GRAY));
		for (EffectLine line : EffectText.lines(ore, tier.get(), piece, tool)) {
			Object[] args = EffectText.hasValue(line) ? new Object[] {EffectText.format(line)} : new Object[0];
			out.add(Component.translatable(line.translationKey(), args)
					.withStyle(line.benefit() ? ChatFormatting.GREEN : ChatFormatting.RED));
		}
		if (piece.isPresent() && EffectText.hasSetPerk(ore)) {
			boolean complete = wearsFullSet(ore);
			out.add(Component.translatable("tradeoff_ores.tooltip.set." + ore.id())
					.withStyle(complete ? ChatFormatting.GOLD : ChatFormatting.GRAY));
		}
	}

	/** O cliente confere o proprio equipamento, sem rede. */
	private static boolean wearsFullSet(OreType ore) {
		Player player = Minecraft.getInstance().player;
		if (player == null) {
			return false;
		}
		List<WornPiece> worn = new ArrayList<>();
		for (EquipmentSlot slot : ARMOR_SLOTS) {
			ItemStack stack = player.getItemBySlot(slot);
			Fusion fusion = stack.isEmpty() ? null : stack.get(ModComponents.FUSION);
			var piece = FusionTargets.armorPiece(stack.getItem());
			var tier = FusionTargets.tier(stack.getItem());
			if (fusion != null && piece.isPresent() && tier.isPresent()) {
				worn.add(new WornPiece(piece.get(), fusion.ore(), tier.get()));
			}
		}
		return EffectMath.fullSet(worn).filter(ore::equals).isPresent();
	}
}
