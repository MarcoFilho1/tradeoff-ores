package io.github.marcofilho1.tradeoffores.fusion;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.marcofilho1.tradeoffores.core.OreType;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;

import org.jspecify.annotations.Nullable;

/**
 * Fusao na mesa de ferraria: peca de ferro/diamante/netherite aceita + lingotes do minerio.
 * A saida e uma copia da peca (encantamentos, dano, nome etc.) com {@code Fusion(ore)},
 * que substitui uma fusao anterior.
 *
 * <p>Sem molde: na 26.1.2 {@link SmithingRecipe#templateIngredient()} devolve {@code Optional},
 * entao a receita deixa o slot de molde vazio (regra de decisao do plano 1, Task 4).
 *
 * <p>A receita so da resultado com lingotes suficientes ({@link FusionTargets#ingotsFor}); o
 * {@code SmithingMenuMixin} gasta essa quantidade ao retirar o resultado.
 */
public class FusionSmithingRecipe implements SmithingRecipe {
	public static final MapCodec<FusionSmithingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			Recipe.CommonInfo.MAP_CODEC.forGetter(r -> r.commonInfo),
			Fusion.ORE_CODEC.fieldOf("ore").forGetter(r -> r.ore),
			Ingredient.CODEC.fieldOf("addition").forGetter(r -> r.addition)
	).apply(i, FusionSmithingRecipe::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, FusionSmithingRecipe> STREAM_CODEC = StreamCodec.composite(
			Recipe.CommonInfo.STREAM_CODEC, r -> r.commonInfo,
			Fusion.ORE_STREAM_CODEC, r -> r.ore,
			Ingredient.CONTENTS_STREAM_CODEC, r -> r.addition,
			FusionSmithingRecipe::new);
	public static final RecipeSerializer<FusionSmithingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	private final Recipe.CommonInfo commonInfo;
	private final OreType ore;
	private final Ingredient addition;
	private @Nullable Ingredient base;
	private @Nullable PlacementInfo placementInfo;

	public FusionSmithingRecipe(Recipe.CommonInfo commonInfo, OreType ore, Ingredient addition) {
		this.commonInfo = commonInfo;
		this.ore = ore;
		this.addition = addition;
	}

	public OreType ore() {
		return ore;
	}

	@Override
	public boolean matches(SmithingRecipeInput input, Level level) {
		if (!input.template().isEmpty() || !addition.test(input.addition())) {
			return false;
		}
		OptionalInt needed = FusionTargets.ingotsFor(input.base().getItem());
		return needed.isPresent() && input.addition().getCount() >= needed.getAsInt();
	}

	@Override
	public ItemStack assemble(SmithingRecipeInput input) {
		ItemStack result = input.base().copyWithCount(1);
		result.set(ModComponents.FUSION, new Fusion(ore));
		return result;
	}

	@Override
	public Optional<Ingredient> templateIngredient() {
		return Optional.empty();
	}

	@Override
	public Ingredient baseIngredient() {
		if (base == null) {
			base = Ingredient.of(FusionTargets.allItems().stream());
		}
		return base;
	}

	@Override
	public Optional<Ingredient> additionIngredient() {
		return Optional.of(addition);
	}

	@Override
	public RecipeSerializer<FusionSmithingRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public PlacementInfo placementInfo() {
		if (placementInfo == null) {
			placementInfo = PlacementInfo.createFromOptionals(
					List.of(Optional.empty(), Optional.of(baseIngredient()), Optional.of(addition)));
		}
		return placementInfo;
	}

	@Override
	public boolean showNotification() {
		return commonInfo.showNotification();
	}

	@Override
	public String group() {
		return "";
	}
}
