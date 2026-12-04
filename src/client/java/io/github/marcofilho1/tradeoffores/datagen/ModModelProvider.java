package io.github.marcofilho1.tradeoffores.datagen;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import io.github.marcofilho1.tradeoffores.TradeoffOres;
import io.github.marcofilho1.tradeoffores.client.render.FusedOreProperty;
import io.github.marcofilho1.tradeoffores.core.BaseTier;
import io.github.marcofilho1.tradeoffores.core.OreType;
import io.github.marcofilho1.tradeoffores.core.ToolKind;
import io.github.marcofilho1.tradeoffores.registry.ModBlocks;
import io.github.marcofilho1.tradeoffores.registry.ModItems;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;

public class ModModelProvider extends FabricModelProvider {
	public ModModelProvider(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators generators) {
		ModBlocks.oreBlocks().values().forEach(generators::createTrivialCube);
	}

	@Override
	public void generateItemModels(ItemModelGenerators generators) {
		Set<OreType> ores = ModBlocks.oreBlocks().keySet();
		for (OreType ore : ores) {
			generators.generateFlatItem(ModItems.raw(ore), ModelTemplates.FLAT_ITEM);
			generators.generateFlatItem(ModItems.fragment(ore), ModelTemplates.FLAT_ITEM);
			generators.generateFlatItem(ModItems.ingot(ore), ModelTemplates.FLAT_ITEM);
		}
		generateFusedTools(generators, ores);
	}

	/**
	 * Substitui a definicao de modelo das 15 ferramentas do jogo que aceitam fusao por uma
	 * selecao pela propriedade tradeoff_ores:fused_ore: sem fusao, o modelo do jogo; com
	 * fusao, o modelo do jogo + a camada item/overlay/<minerio>_<ferramenta>.
	 */
	private static void generateFusedTools(ItemModelGenerators generators, Set<OreType> ores) {
		FusedOreProperty.register();
		for (ToolKind tool : ToolKind.values()) {
			String toolId = tool.name().toLowerCase(Locale.ROOT);
			List<SelectItemModel.SwitchCase<OreType>> overlays = new ArrayList<>();
			for (OreType ore : ores) {
				Identifier overlay = TradeoffOres.id("item/overlay/" + ore.id() + "_" + toolId);
				ModelTemplates.FLAT_HANDHELD_ITEM.create(overlay, TextureMapping.layer0(new Material(overlay)), generators.modelOutput);
				overlays.add(ItemModelUtils.when(ore, ItemModelUtils.plainModel(overlay)));
			}
			for (BaseTier tier : BaseTier.values()) {
				Item item = BuiltInRegistries.ITEM.getValue(
						Identifier.withDefaultNamespace(tier.name().toLowerCase(Locale.ROOT) + "_" + toolId));
				ItemModel.Unbaked vanilla = ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item));
				List<SelectItemModel.SwitchCase<OreType>> cases = overlays.stream()
						.map(c -> ItemModelUtils.when(c.values(), ItemModelUtils.composite(vanilla, c.model())))
						.toList();
				generators.itemModelOutput.accept(item, ItemModelUtils.select(new FusedOreProperty(), vanilla, cases));
			}
		}
	}
}
