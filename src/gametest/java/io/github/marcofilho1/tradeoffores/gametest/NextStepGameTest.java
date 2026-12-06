package io.github.marcofilho1.tradeoffores.gametest;

import java.util.Optional;

import io.github.marcofilho1.tradeoffores.core.NextStep;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.registry.ModItems;
import io.github.marcofilho1.tradeoffores.registry.NextStepHints;

import net.minecraft.ChatFormatting;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

/** Cada bruto, fragmento e lingote tem uma linha cinza de proximo passo; outros itens nao tem. */
public class NextStepGameTest {
	private static void expectHint(GameTestHelper helper, Item item, NextStep step) {
		Optional<Component> line = NextStepHints.line(new ItemStack(item));
		helper.assertTrue(line.isPresent(), item + ": sem dica");
		helper.assertTrue(line.get().getContents() instanceof TranslatableContents t
				&& t.getKey().equals(step.translationKey()), item + ": chave errada");
		helper.assertTrue(TextColor.fromLegacyFormat(ChatFormatting.GRAY).equals(line.get().getStyle().getColor()),
				item + ": cor nao e cinza");
	}

	@GameTest
	public void cadaItemIntermediarioTemDica(GameTestHelper helper) {
		for (OreType ore : OreType.values()) {
			expectHint(helper, ModItems.raw(ore), NextStep.RAW);
			expectHint(helper, ModItems.fragment(ore), NextStep.FRAGMENT);
			expectHint(helper, ModItems.ingot(ore), NextStep.INGOT);
		}
		helper.succeed();
	}

	@GameTest
	public void itensDoJogoNaoTemDica(GameTestHelper helper) {
		for (Item item : new Item[] {Items.RAW_IRON, Items.IRON_INGOT, Items.DIAMOND_PICKAXE, Items.STONE}) {
			helper.assertTrue(NextStepHints.line(new ItemStack(item)).isEmpty(), item + ": nao deveria ter dica");
		}
		helper.succeed();
	}
}
