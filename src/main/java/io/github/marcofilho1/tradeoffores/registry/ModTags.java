package io.github.marcofilho1.tradeoffores.registry;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.core.OreType;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModTags {
	private ModTags() {}

	/** Tag de itens tradeoff_ores:ingots/<id>. */
	public static TagKey<Item> ingots(OreType ore) {
		return TagKey.create(Registries.ITEM, TradeoffOres.id("ingots/" + ore.id()));
	}
}
