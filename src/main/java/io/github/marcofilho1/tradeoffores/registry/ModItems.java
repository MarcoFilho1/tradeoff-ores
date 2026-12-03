package io.github.marcofilho1.tradeoffores.registry;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.core.OreProfiles;
import io.github.marcofilho1.tradeoffores.core.OreType;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

/** Itens dos minerios (bruto, fragmento, lingote). So registra os tipos que tem perfil. */
public final class ModItems {
	private static final Map<OreType, Item> RAW = new EnumMap<>(OreType.class);
	private static final Map<OreType, Item> FRAGMENT = new EnumMap<>(OreType.class);
	private static final Map<OreType, Item> INGOT = new EnumMap<>(OreType.class);

	static {
		for (OreType ore : OreType.values()) {
			if (OreProfiles.of(ore).isEmpty()) {
				continue;
			}
			RAW.put(ore, simple("raw_" + ore.id()));
			FRAGMENT.put(ore, simple(ore.id() + "_fragment"));
			INGOT.put(ore, simple(ore.id() + "_ingot"));
		}
	}

	private ModItems() {}

	private static Item simple(String path) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, TradeoffOres.id(path));
		return Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key)));
	}

	/** Todos os itens de minerio, na ordem do enum. */
	public static List<Item> all() {
		List<Item> items = new ArrayList<>();
		for (OreType ore : OreType.values()) {
			if (RAW.containsKey(ore)) {
				items.add(RAW.get(ore));
				items.add(FRAGMENT.get(ore));
				items.add(INGOT.get(ore));
			}
		}
		return items;
	}

	/** Chamar na inicializacao do mod para forcar o registro. */
	public static void init() {}

	private static Item get(Map<OreType, Item> map, OreType ore) {
		Item item = map.get(ore);
		if (item == null) {
			throw new IllegalArgumentException("Minerio sem perfil: " + ore);
		}
		return item;
	}

	public static Item raw(OreType ore) {
		return get(RAW, ore);
	}

	public static Item fragment(OreType ore) {
		return get(FRAGMENT, ore);
	}

	public static Item ingot(OreType ore) {
		return get(INGOT, ore);
	}
}
