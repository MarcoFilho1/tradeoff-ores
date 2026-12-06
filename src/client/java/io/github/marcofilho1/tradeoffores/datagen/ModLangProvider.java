package io.github.marcofilho1.tradeoffores.datagen;

import java.util.concurrent.CompletableFuture;

import io.github.marcofilho1.tradeoffores.core.NextStep;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.registry.ModBlocks;
import io.github.marcofilho1.tradeoffores.registry.ModCreativeTab;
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
		builder.add(ModBlocks.deepslateBrasitaOre(), pt ? "Minério de brasita de ardosiabissal" : "Deepslate brasite ore");
		builder.add(ModCreativeTab.TITLE_KEY, "Tradeoff Ores");
		tooltips(builder);
	}

	private void tooltips(TranslationBuilder b) {
		// duas linhas curtas (ate cerca de 36 caracteres) para caber na janela com escala de interface maior
		nextStep(b, NextStep.RAW,
				"Coloque na fornalha ou no alto-forno", "para ter 1 fragmento.",
				"Smelt in a furnace or blast furnace", "to get 1 fragment.");
		nextStep(b, NextStep.FRAGMENT,
				"Junte 4 na bancada de trabalho", "para ter 1 lingote.",
				"Combine 4 at a crafting table", "to get 1 ingot.");
		nextStep(b, NextStep.INGOT,
				"Funda na bancada de ferraria com uma", "peça de ferro, diamante ou netherite.",
				"Fuse at the smithing table with an", "iron, diamond or netherite piece.");
		b.add("tradeoff_ores.tooltip.strength", pt ? "Força da base: %s" : "Base strength: %s");
		set(b, "celerita",
				"Conjunto completo: embalo de mineração (+4% por bloco, até +20%)",
				"Full set: mining momentum (+4% per block, up to +20%)");
		set(b, "brasita",
				"Conjunto completo: 60% menos recuo",
				"Full set: 60% less knockback");
		set(b, "vitalita",
				"Conjunto completo: com menos de 4 corações, Regeneração I por 5 s (recarga de 2 min)",
				"Full set: below 4 hearts, Regeneration I for 5 s (2 min cooldown)");
		set(b, "pluminita",
				"Conjunto completo: dano de queda pela metade e não pisoteia terra arada",
				"Full set: half fall damage and does not trample farmland");
		set(b, "zefirita",
				"Conjunto completo: correr não gasta fome",
				"Full set: sprinting costs no hunger");
		set(b, "umbrita",
				"Conjunto completo: o Warden e os sensores de sculk não percebem os passos",
				"Full set: the Warden and sculk sensors do not notice your steps");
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
		b.add("tradeoff_ores.tooltip.attr.attack_knockback", pt ? "%s de repulsão" : "%s knockback");
		b.add("tradeoff_ores.tooltip.attr.max_health", pt ? "%s de vida máxima (corações)" : "%s hearts of max health");
		b.add("tradeoff_ores.tooltip.attr.jump_strength", pt ? "%s de força do pulo" : "%s jump strength");
		b.add("tradeoff_ores.tooltip.attr.safe_fall_distance", pt ? "%s de queda sem dano (blocos)" : "%s blocks of safe fall");
		b.add("tradeoff_ores.tooltip.attr.armor", pt ? "%s de proteção da armadura" : "%s armor protection");
		b.add("tradeoff_ores.tooltip.attr.block_interaction_range", pt ? "%s de alcance (blocos)" : "%s block reach");
		b.add("tradeoff_ores.tooltip.attr.entity_interaction_range", pt ? "%s de alcance de ataque (blocos)" : "%s attack reach");
		b.add("tradeoff_ores.tooltip.special.exhaustion", pt ? "%s de exaustão (a fome cai mais rápido)" : "%s exhaustion (hunger drops faster)");
		b.add("tradeoff_ores.tooltip.special.detection", pt ? "−%s de distância de detecção dos mobs" : "−%s mob detection distance");
		b.add("tradeoff_ores.tooltip.brasita.pickaxe_line", pt ? "Quebra pedra em linha de 3 blocos" : "Breaks stone in a line of 3 blocks");
		b.add("tradeoff_ores.tooltip.brasita.pickaxe_area", pt ? "Quebra pedra em área de 3×3 blocos" : "Breaks stone in a 3×3 area");
		b.add("tradeoff_ores.tooltip.brasita.axe_shield_disable", pt
				? "Escudo do alvo desligado por %s× o tempo" : "Target's shield disabled for %s× the time");
		b.add("tradeoff_ores.tooltip.brasita.hoe_line", pt ? "Colhe plantações maduras em linha de 3" : "Harvests ripe crops in a line of 3");
		b.add("tradeoff_ores.tooltip.brasita.hoe_area", pt ? "Colhe plantações maduras em área de 3×3" : "Harvests ripe crops in a 3×3 area");
		b.add("tradeoff_ores.tooltip.brasita.hoe_cost", pt ? "Não replanta e gasta fome" : "Does not replant and costs hunger");
		b.add("tradeoff_ores.tooltip.vitalita.pickaxe_heal", pt
				? "Quebrar minério cura %s (corações), 1 vez a cada 10 s" : "Breaking ore heals %s hearts (once every 10 s)");
		b.add("tradeoff_ores.tooltip.vitalita.axe_apple", pt
				? "Folhas dão uma maçã extra com %s de chance" : "Leaves drop an extra apple with %s chance");
		b.add("tradeoff_ores.tooltip.vitalita.shovel_seed", pt
				? "Grama cavada dá semente extra com %s de chance" : "Dug grass gives an extra seed with %s chance");
		b.add("tradeoff_ores.tooltip.vitalita.shovel_sapling", pt
				? "Grama cavada dá muda extra com %s de chance" : "Dug grass gives an extra sapling with %s chance");
		b.add("tradeoff_ores.tooltip.vitalita.hoe_grow", pt
				? "Ao arar, cada plantação ao redor cresce com %s de chance" : "When tilling, each nearby crop grows with %s chance");
		b.add("tradeoff_ores.tooltip.vitalita.hoe_cost", pt ? "Gasta fome" : "Costs hunger");
		b.add("tradeoff_ores.tooltip.vitalita.sword_lifesteal", pt ? "Cura %s do dano causado" : "Heals %s of the damage dealt");
		b.add("tradeoff_ores.tooltip.pluminita.pickaxe_air", pt
				? "Cavar no ar: lentidão ÷%s (o jogo usa ÷5)" : "Mining in the air: slowdown ÷%s (the game uses ÷5)");
		b.add("tradeoff_ores.tooltip.pluminita.axe_air", pt
				? "Cortar no ar: lentidão ÷%s (o jogo usa ÷5)" : "Chopping in the air: slowdown ÷%s (the game uses ÷5)");
		b.add("tradeoff_ores.tooltip.pluminita.shovel_launch", pt
				? "Shift + botão direito: joga cerca de 1 bloco para cima (recarga de %s s)" : "Shift + right click: launches you about 1 block up (%s s cooldown)");
		b.add("tradeoff_ores.tooltip.pluminita.shovel_cost", pt ? "Gasta 2 de durabilidade por uso" : "Costs 2 durability per use");
		b.add("tradeoff_ores.tooltip.pluminita.sword_air", pt ? "Golpes na queda causam ×%s de dano" : "Falling hits deal ×%s damage");
		b.add("tradeoff_ores.tooltip.pluminita.sword_ground", pt ? "Golpes no chão causam ×%s de dano" : "Hits on the ground deal ×%s damage");
		b.add("tradeoff_ores.tooltip.umbrita.pickaxe_silent", pt
				? "Quebrar blocos sem barulho (%s de chance)" : "Breaks blocks silently (%s chance)");
		b.add("tradeoff_ores.tooltip.umbrita.shovel_silent", pt
				? "Cavar sem barulho (%s de chance)" : "Digs silently (%s chance)");
		b.add("tradeoff_ores.tooltip.umbrita.axe_blind", pt ? "O golpe deixa o alvo cego por %s s" : "The hit blinds the target for %s s");
		b.add("tradeoff_ores.tooltip.umbrita.hoe_dark", pt
				? "Plantações crescem no escuro (raio em blocos: %s)" : "Crops grow in the dark within %s blocks");
		b.add("tradeoff_ores.tooltip.umbrita.sword_back", pt ? "Golpes pelas costas causam ×%s de dano" : "Hits from behind deal ×%s damage");
		b.add("tradeoff_ores.tooltip.umbrita.sword_front", pt ? "Golpes de frente causam ×%s de dano" : "Hits from the front deal ×%s damage");
	}

	private void nextStep(TranslationBuilder b, NextStep step, String pt1, String pt2, String en1, String en2) {
		var keys = step.translationKeys();
		b.add(keys.get(0), pt ? pt1 : en1);
		b.add(keys.get(1), pt ? pt2 : en2);
	}

	private void set(TranslationBuilder b, String ore, String ptText, String enText) {
		b.add("tradeoff_ores.tooltip.set." + ore, pt ? ptText : enText);
	}
}
