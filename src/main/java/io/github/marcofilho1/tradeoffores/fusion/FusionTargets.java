package io.github.marcofilho1.tradeoffores.fusion;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalInt;

import io.github.marcofilho1.tradeoffores.core.ArmorPiece;
import io.github.marcofilho1.tradeoffores.core.BaseTier;
import io.github.marcofilho1.tradeoffores.core.ToolKind;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

/**
 * Quais itens do jogo aceitam fusao: iron_/diamond_/netherite_ + helmet/chestplate/leggings/boots/
 * pickaxe/axe/shovel/hoe/sword. Lancas, maca e o resto ficam de fora.
 */
public final class FusionTargets {
	/** Uma peca aceita: base e (peca de armadura ou ferramenta). */
	public record Target(BaseTier tier, Optional<ArmorPiece> armorPiece, Optional<ToolKind> toolKind) {
		public int ingots() {
			return armorPiece.map(ArmorPiece::ingots).orElseGet(() -> toolKind.orElseThrow().ingots());
		}
	}

	private static final List<String> SUFFIXES =
			List.of("helmet", "chestplate", "leggings", "boots", "pickaxe", "axe", "shovel", "hoe", "sword");

	private FusionTargets() {}

	/** Funcao pura sobre o caminho do id no registro (ex.: "diamond_chestplate"). */
	public static Optional<Target> parse(String path) {
		int cut = path.indexOf('_');
		if (cut < 0) {
			return Optional.empty();
		}
		Optional<BaseTier> tier = tierOf(path.substring(0, cut));
		if (tier.isEmpty()) {
			return Optional.empty();
		}
		String suffix = path.substring(cut + 1);
		Optional<ArmorPiece> piece = switch (suffix) {
			case "helmet" -> Optional.of(ArmorPiece.HEAD);
			case "chestplate" -> Optional.of(ArmorPiece.CHEST);
			case "leggings" -> Optional.of(ArmorPiece.LEGS);
			case "boots" -> Optional.of(ArmorPiece.FEET);
			default -> Optional.empty();
		};
		Optional<ToolKind> tool = switch (suffix) {
			case "pickaxe" -> Optional.of(ToolKind.PICKAXE);
			case "axe" -> Optional.of(ToolKind.AXE);
			case "shovel" -> Optional.of(ToolKind.SHOVEL);
			case "hoe" -> Optional.of(ToolKind.HOE);
			case "sword" -> Optional.of(ToolKind.SWORD);
			default -> Optional.empty();
		};
		if (piece.isEmpty() && tool.isEmpty()) {
			return Optional.empty();
		}
		return Optional.of(new Target(tier.get(), piece, tool));
	}

	private static Optional<BaseTier> tierOf(String prefix) {
		return switch (prefix) {
			case "iron" -> Optional.of(BaseTier.IRON);
			case "diamond" -> Optional.of(BaseTier.DIAMOND);
			case "netherite" -> Optional.of(BaseTier.NETHERITE);
			default -> Optional.empty();
		};
	}

	public static Optional<Target> target(Item item) {
		Identifier id = BuiltInRegistries.ITEM.getKey(item);
		if (!Identifier.DEFAULT_NAMESPACE.equals(id.getNamespace())) {
			return Optional.empty();
		}
		return parse(id.getPath());
	}

	public static Optional<BaseTier> tier(Item item) {
		return target(item).map(Target::tier);
	}

	public static Optional<ArmorPiece> armorPiece(Item item) {
		return target(item).flatMap(Target::armorPiece);
	}

	public static Optional<ToolKind> toolKind(Item item) {
		return target(item).flatMap(Target::toolKind);
	}

	/** Lingotes que a fusao gasta nessa peca. */
	public static OptionalInt ingotsFor(Item item) {
		return target(item).map(t -> OptionalInt.of(t.ingots())).orElseGet(OptionalInt::empty);
	}

	/** Todos os itens aceitos que existem no registro do jogo. */
	public static List<Item> allItems() {
		List<Item> items = new ArrayList<>();
		for (BaseTier tier : BaseTier.values()) {
			for (String suffix : SUFFIXES) {
				Identifier id = Identifier.withDefaultNamespace(tier.name().toLowerCase(Locale.ROOT) + "_" + suffix);
				BuiltInRegistries.ITEM.getOptional(id).ifPresent(items::add);
			}
		}
		return items;
	}
}
