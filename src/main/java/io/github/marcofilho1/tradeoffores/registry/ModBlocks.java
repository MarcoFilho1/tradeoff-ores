package io.github.marcofilho1.tradeoffores.registry;

import java.util.EnumMap;
import java.util.Map;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.core.OreBlockProps;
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

/** Blocos dos minerios. Registra todos os tipos de minerio. */
public final class ModBlocks {
	private static final Map<OreType, Block> ORE_BLOCKS = new EnumMap<>(OreType.class);
	private static final Map<OreType, Item> ORE_BLOCK_ITEMS = new EnumMap<>(OreType.class);

	static {
		for (OreType ore : OreType.values()) {
			OreBlockProps props = ore.blockProps();
			ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, TradeoffOres.id(ore.id() + "_ore"));
			Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, new Block(BlockBehaviour.Properties.of()
					.setId(blockKey)
					.strength(props.hardness(), props.resistance())
					.sound(soundType(props.soundId()))
					.requiresCorrectToolForDrops()));
			ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, blockKey.identifier());
			Item item = Registry.register(BuiltInRegistries.ITEM, itemKey,
					new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
			ORE_BLOCKS.put(ore, block);
			ORE_BLOCK_ITEMS.put(ore, item);
		}
	}

	private ModBlocks() {}

	private static SoundType soundType(String id) {
		return switch (id) {
			case "tuff" -> SoundType.TUFF;
			case "stone" -> SoundType.STONE;
			case "dripstone_block" -> SoundType.DRIPSTONE_BLOCK;
			case "calcite" -> SoundType.CALCITE;
			case "deepslate" -> SoundType.DEEPSLATE;
			default -> throw new IllegalArgumentException("Som desconhecido: " + id);
		};
	}

	/** Chamar na inicializacao do mod para forcar o registro. */
	public static void init() {}

	public static Block oreBlock(OreType ore) {
		Block block = ORE_BLOCKS.get(ore);
		if (block == null) {
			throw new IllegalArgumentException("Minerio sem bloco: " + ore);
		}
		return block;
	}

	public static Map<OreType, Block> oreBlocks() {
		return Map.copyOf(ORE_BLOCKS);
	}
}
