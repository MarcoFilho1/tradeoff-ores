package io.github.marcofilho1.tradeoffores.registry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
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

	/** Brasita na deepslate, como o ferro de deepslate do jogo. Dropa o bruto da Brasita. */
	private static final Block DEEPSLATE_BRASITA_ORE;

	static {
		for (OreType ore : OreType.values()) {
			Block block = registerOre(ore.id() + "_ore", ore.blockProps());
			ORE_BLOCKS.put(ore, block);
		}
		DEEPSLATE_BRASITA_ORE = registerOre("deepslate_brasita_ore", new OreBlockProps(4.5f, 3.0f, "deepslate"));
	}

	private static Block registerOre(String path, OreBlockProps props) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, TradeoffOres.id(path));
		Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, new Block(BlockBehaviour.Properties.of()
				.setId(blockKey)
				.strength(props.hardness(), props.resistance())
				.sound(soundType(props.soundId()))
				.requiresCorrectToolForDrops()));
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, blockKey.identifier());
		Registry.register(BuiltInRegistries.ITEM, itemKey,
				new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
		return block;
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
		// Copia em ordem do enum OreType (Map.copyOf tem ordem aleatoria e quebra o datagen).
		return Collections.unmodifiableMap(new EnumMap<>(ORE_BLOCKS));
	}

	/** Brasita de deepslate (bloco extra da Brasita). */
	public static Block deepslateBrasitaOre() {
		return DEEPSLATE_BRASITA_ORE;
	}

	/** Todos os blocos de minerio do mod: um por minerio, mais a Brasita de deepslate. */
	public static List<Block> allOreBlocks() {
		List<Block> all = new ArrayList<>(ORE_BLOCKS.values());
		all.add(DEEPSLATE_BRASITA_ORE);
		return List.copyOf(all);
	}
}
