package io.github.marcofilho1.tradeoffores.mixin;

import io.github.marcofilho1.tradeoffores.fusion.FusionSmithingRecipe;
import io.github.marcofilho1.tradeoffores.fusion.FusionTargets;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Na fusao, retirar o resultado gasta {@link FusionTargets#ingotsFor} lingotes do slot de adicao,
 * em vez do 1 item do jogo.
 */
@Mixin(SmithingMenu.class)
abstract class SmithingMenuMixin extends ItemCombinerMenu {
	/** Lingotes a gastar alem do 1 que o jogo ja gasta; calculado antes dos slots mudarem. */
	@Unique
	private int tradeoffOres$extraIngots;

	private SmithingMenuMixin(@Nullable MenuType<?> type, int id, Inventory inventory, ContainerLevelAccess access,
			ItemCombinerMenuSlotDefinition slots) {
		super(type, id, inventory, access, slots);
	}

	@Inject(method = "onTake", at = @At("HEAD"))
	private void tradeoffOres$rememberIngots(Player player, ItemStack carried, CallbackInfo ci) {
		RecipeHolder<?> used = this.resultSlots.getRecipeUsed();
		boolean fusion = used != null && used.value() instanceof FusionSmithingRecipe;
		this.tradeoffOres$extraIngots = fusion
				? FusionTargets.ingotsFor(this.inputSlots.getItem(SmithingMenu.BASE_SLOT).getItem()).orElse(1) - 1
				: 0;
	}

	@Inject(method = "onTake", at = @At("TAIL"))
	private void tradeoffOres$spendExtraIngots(Player player, ItemStack carried, CallbackInfo ci) {
		int extra = this.tradeoffOres$extraIngots;
		this.tradeoffOres$extraIngots = 0;
		if (extra <= 0) {
			return;
		}
		ItemStack addition = this.inputSlots.getItem(SmithingMenu.ADDITIONAL_SLOT);
		if (!addition.isEmpty()) {
			addition.shrink(extra);
			this.inputSlots.setItem(SmithingMenu.ADDITIONAL_SLOT, addition);
		}
	}
}
