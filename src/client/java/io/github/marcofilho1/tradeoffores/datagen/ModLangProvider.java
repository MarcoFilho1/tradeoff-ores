package io.github.marcofilho1.tradeoffores.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.registry.ModBlocks;
import io.github.marcofilho1.tradeoffores.registry.ModItems;

import net.minecraft.core.HolderLookup;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;

/** Nomes em pt_br e en_us. Uma entrada por minerio. */
public class ModLangProvider extends FabricLanguageProvider {
	private final boolean pt;

	public ModLangProvider(FabricPackOutput output, String languageCode, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, languageCode, registries);
		this.pt = languageCode.equals("pt_br");
	}

	private String[] names(OreType ore) {
		// {nome, minerio, bruto, fragmento, lingote}
		return switch (ore) {
			case CELERITA -> pt
					? new String[] {"Celerita", "Minério de celerita", "Celerita bruta", "Fragmento de celerita", "Lingote de celerita"}
					: new String[] {"Celerite", "Celerite ore", "Raw celerite", "Celerite fragment", "Celerite ingot"};
			case BRASITA -> pt
					? new String[] {"Brasita", "Minério de brasita", "Brasita bruta", "Fragmento de brasita", "Lingote de brasita"}
					: new String[] {"Brasite", "Brasite ore", "Raw brasite", "Brasite fragment", "Brasite ingot"};
			case VITALITA -> pt
					? new String[] {"Vitalita", "Minério de vitalita", "Vitalita bruta", "Fragmento de vitalita", "Lingote de vitalita"}
					: new String[] {"Vitalite", "Vitalite ore", "Raw vitalite", "Vitalite fragment", "Vitalite ingot"};
			case PLUMINITA -> pt
					? new String[] {"Pluminita", "Minério de pluminita", "Pluminita bruta", "Fragmento de pluminita", "Lingote de pluminita"}
					: new String[] {"Pluminite", "Pluminite ore", "Raw pluminite", "Pluminite fragment", "Pluminite ingot"};
			case ZEFIRITA -> pt
					? new String[] {"Zefirita", "Minério de zefirita", "Zefirita bruta", "Fragmento de zefirita", "Lingote de zefirita"}
					: new String[] {"Zephyrite", "Zephyrite ore", "Raw zephyrite", "Zephyrite fragment", "Zephyrite ingot"};
			case UMBRITA -> pt
					? new String[] {"Umbrita", "Minério de umbrita", "Umbrita bruta", "Fragmento de umbrita", "Lingote de umbrita"}
					: new String[] {"Umbrite", "Umbrite ore", "Raw umbrite", "Umbrite fragment", "Umbrite ingot"};
		};
	}

	@Override
	public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder builder) {
		for (OreType ore : ModBlocks.oreBlocks().keySet()) {
			String[] n = names(ore);
			builder.add("tradeoff_ores.ore." + ore.id(), n[0]);
			builder.add(ModBlocks.oreBlock(ore), n[1]);
			builder.add(ModItems.raw(ore), n[2]);
			builder.add(ModItems.fragment(ore), n[3]);
			builder.add(ModItems.ingot(ore), n[4]);
		}
		tooltips(builder);
	}

	private void tooltips(TranslationBuilder b) {
		b.add("tradeoff_ores.tooltip.strength", pt ? "Força da base: %s" : "Base strength: %s");
		b.add("tradeoff_ores.tooltip.set.celerita", pt
				? "Conjunto completo: embalo de mineração (+4% por bloco, até +20%)"
				: "Full set: mining momentum (+4% per block, up to +20%)");
		b.add("tradeoff_ores.tooltip.attr.block_break_speed", pt ? "%s de velocidade de mineração" : "%s mining speed");
		b.add("tradeoff_ores.tooltip.attr.movement_speed", pt ? "%s de velocidade de movimento" : "%s movement speed");
		b.add("tradeoff_ores.tooltip.attr.attack_speed", pt ? "%s de velocidade de ataque" : "%s attack speed");
		b.add("tradeoff_ores.tooltip.attr.attack_damage", pt ? "%s de dano" : "%s damage");
		b.add("tradeoff_ores.tooltip.durability", pt ? "Gasta ×%s de durabilidade" : "Uses ×%s durability");
		b.add("tradeoff_ores.tooltip.celerita.axe_benefit", pt ? "Derruba até %s toras de uma vez" : "Fells up to %s logs at once");
		b.add("tradeoff_ores.tooltip.celerita.axe_cost", pt
				? "Cada tora extra gasta durabilidade e fome" : "Each extra log costs durability and hunger");
		b.add("tradeoff_ores.tooltip.celerita.shovel_benefit", pt ? "Quebra também o bloco de cima" : "Also breaks the block above");
		b.add("tradeoff_ores.tooltip.celerita.hoe_line", pt ? "Ara uma linha de 3 blocos" : "Tills a line of 3 blocks");
		b.add("tradeoff_ores.tooltip.celerita.hoe_area", pt ? "Ara uma área de 3×3 blocos" : "Tills a 3×3 area");
	}
}
