package io.github.marcofilho1.tradeoffores.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.registry.ModBlocks;
import io.github.marcofilho1.tradeoffores.registry.ModItems;

import net.minecraft.core.HolderLookup;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;

/** Nomes em pt_br e en_us. Plano 2 acrescenta uma linha por minerio. */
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
			default -> throw new IllegalStateException("Sem nomes para " + ore);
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
	}
}
