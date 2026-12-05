package io.github.marcofilho1.tradeoffores.fusion;

import java.util.Arrays;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.github.marcofilho1.tradeoffores.core.OreType;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Componente tradeoff_ores:fusion: o minerio fundido na peca. */
public record Fusion(OreType ore) {
	/** Codec do minerio pelo id em minusculas (ex.: "celerita"). */
	public static final Codec<OreType> ORE_CODEC = Codec.STRING.comapFlatMap(Fusion::parseOre, OreType::id);
	public static final StreamCodec<RegistryFriendlyByteBuf, OreType> ORE_STREAM_CODEC =
			ByteBufCodecs.STRING_UTF8.map(id -> parseOre(id).getOrThrow(), OreType::id).cast();

	public static final Codec<Fusion> CODEC = RecordCodecBuilder.create(i -> i.group(
			ORE_CODEC.fieldOf("ore").forGetter(Fusion::ore)).apply(i, Fusion::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, Fusion> STREAM_CODEC =
			StreamCodec.composite(ORE_STREAM_CODEC, Fusion::ore, Fusion::new);

	private static DataResult<OreType> parseOre(String id) {
		return Arrays.stream(OreType.values())
				.filter(ore -> ore.id().equals(id))
				.findFirst()
				.map(DataResult::success)
				.orElseGet(() -> DataResult.error(() -> "Minerio desconhecido: " + id));
	}
}
