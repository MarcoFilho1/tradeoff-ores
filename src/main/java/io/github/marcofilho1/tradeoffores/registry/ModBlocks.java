package io.github.marcofilho1.tradeoffores.registry;

import java.util.EnumMap;
import java.util.Map;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.core.OreProfiles;
import io.github.marcofilho1.tradeoffores.core.OreType;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Blocos dos minerios. So registra os tipos que tem perfil. */
public final class ModBlocks {
	private static final Map<OreType, Block> ORE_BLOCKS = new EnumMap<>(OreType.class);
	private static final Map<OreType, Item> ORE_BLOCK_ITEMS = new EnumMap<>(OreType.class);

	static {
		for (OreType ore : OreType.values()) {
			if (OreProfiles.of(ore).isEmpty()) {
				continue;
			}
			ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, TradeoffOres.id(ore.id() + "_ore"));
			Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, new Block(BlockBehaviour.Properties.of()
					.setId(blockKey)
					.strength(4.5f, 3.0f)
					.sound(SoundType.TUFF)
					.requiresCorrectToolForDrops()));
			ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, blockKey.identifier());
			Item item = Registry.register(BuiltInRegistries.ITEM, itemKey,
					new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
			ORE_BLOCKS.put(ore, block);
			ORE_BLOCK_ITEMS.put(ore, item);
		}
	}

	private ModBlocks() {}

	/** Chamar na inicializacao do mod para forcar o registro. */
	public static void init() {}

	public static Block oreBlock(OreType ore) {
		Block block = ORE_BLOCKS.get(ore);
		if (block == null) {
			throw new IllegalArgumentException("Minerio sem perfil: " + ore);
		}
		return block;
	}

	public static Map<OreType, Block> oreBlocks() {
		return Map.copyOf(ORE_BLOCKS);
	}
}
