package io.github.marcofilho1.tradeoffores.worldgen;

import java.util.stream.Stream;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.marcofilho1.tradeoffores.TradeoffOres;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.material.Fluid;

/** Mantem a posicao so se ha fluido da tag num cubo de raio {@code radius} em volta dela. */
public final class NearFluidPlacement extends PlacementModifier {
	public static final MapCodec<NearFluidPlacement> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			TagKey.hashedCodec(Registries.FLUID).fieldOf("fluid").forGetter(p -> p.fluid),
			Codec.intRange(0, 16).fieldOf("radius").forGetter(p -> p.radius)
	).apply(i, NearFluidPlacement::new));

	public static final PlacementModifierType<NearFluidPlacement> TYPE = Registry.register(
			BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, TradeoffOres.id("near_fluid"), () -> CODEC);

	/** Chamar na inicializacao do mod para forcar o registro. */
	public static void init() {}

	private final TagKey<Fluid> fluid;
	private final int radius;

	public NearFluidPlacement(TagKey<Fluid> fluid, int radius) {
		this.fluid = fluid;
		this.radius = radius;
	}

	@Override
	public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos origin) {
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius; dy <= radius; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
					if (context.getBlockState(cursor).getFluidState().is(fluid)) {
						return Stream.of(origin);
					}
				}
			}
		}
		return Stream.empty();
	}

	@Override
	public PlacementModifierType<?> type() {
		return TYPE;
	}
}
