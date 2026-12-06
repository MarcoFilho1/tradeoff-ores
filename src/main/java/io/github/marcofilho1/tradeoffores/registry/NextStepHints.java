package io.github.marcofilho1.tradeoffores.registry;

import java.util.Optional;

import io.github.marcofilho1.tradeoffores.core.NextStep;
import io.github.marcofilho1.tradeoffores.core.OreType;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Dica cinza de proximo passo para o bruto, o fragmento e o lingote de cada minerio. */
public final class NextStepHints {
	private NextStepHints() {}

	public static Optional<NextStep> step(Item item) {
		for (OreType ore : OreType.values()) {
			if (item == ModItems.raw(ore)) return Optional.of(NextStep.RAW);
			if (item == ModItems.fragment(ore)) return Optional.of(NextStep.FRAGMENT);
			if (item == ModItems.ingot(ore)) return Optional.of(NextStep.INGOT);
		}
		return Optional.empty();
	}

	public static Optional<Component> line(ItemStack stack) {
		return step(stack.getItem())
				.map(step -> Component.translatable(step.translationKey()).withStyle(ChatFormatting.GRAY));
	}
}
