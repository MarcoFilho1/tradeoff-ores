package io.github.marcofilho1.tradeoffores.fusion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.OptionalInt;

import io.github.marcofilho1.tradeoffores.core.ArmorPiece;
import io.github.marcofilho1.tradeoffores.core.BaseTier;
import io.github.marcofilho1.tradeoffores.core.ToolKind;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Items;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class FusionTargetsTest {
	@BeforeAll
	static void bootstrap() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void peitoralDeDiamante() {
		assertEquals(Optional.of(ArmorPiece.CHEST), FusionTargets.armorPiece(Items.DIAMOND_CHESTPLATE));
		assertEquals(Optional.empty(), FusionTargets.toolKind(Items.DIAMOND_CHESTPLATE));
		assertEquals(Optional.of(BaseTier.DIAMOND), FusionTargets.tier(Items.DIAMOND_CHESTPLATE));
		assertEquals(OptionalInt.of(4), FusionTargets.ingotsFor(Items.DIAMOND_CHESTPLATE));
	}

	@Test
	void paDeFerro() {
		assertEquals(Optional.of(ToolKind.SHOVEL), FusionTargets.toolKind(Items.IRON_SHOVEL));
		assertEquals(Optional.empty(), FusionTargets.armorPiece(Items.IRON_SHOVEL));
		assertEquals(Optional.of(BaseTier.IRON), FusionTargets.tier(Items.IRON_SHOVEL));
		assertEquals(OptionalInt.of(1), FusionTargets.ingotsFor(Items.IRON_SHOVEL));
	}

	@Test
	void enxadaDeNetherite() {
		assertEquals(Optional.of(ToolKind.HOE), FusionTargets.toolKind(Items.NETHERITE_HOE));
		assertEquals(Optional.of(BaseTier.NETHERITE), FusionTargets.tier(Items.NETHERITE_HOE));
		assertEquals(OptionalInt.of(2), FusionTargets.ingotsFor(Items.NETHERITE_HOE));
	}

	@Test
	void picaretaNaoViraMachado() {
		assertEquals(Optional.of(ToolKind.PICKAXE), FusionTargets.toolKind(Items.DIAMOND_PICKAXE));
		assertEquals(Optional.of(ToolKind.AXE), FusionTargets.toolKind(Items.DIAMOND_AXE));
	}

	@Test
	void capaceteDeOuroFicaDeFora() {
		assertTrue(FusionTargets.tier(Items.GOLDEN_HELMET).isEmpty());
		assertTrue(FusionTargets.armorPiece(Items.GOLDEN_HELMET).isEmpty());
		assertTrue(FusionTargets.ingotsFor(Items.GOLDEN_HELMET).isEmpty());
	}

	@Test
	void macaFicaDeFora() {
		assertTrue(FusionTargets.tier(Items.MACE).isEmpty());
		assertTrue(FusionTargets.toolKind(Items.MACE).isEmpty());
		assertTrue(FusionTargets.ingotsFor(Items.MACE).isEmpty());
	}

	@Test
	void lancaFicaDeFora() {
		assertTrue(FusionTargets.ingotsFor(Items.IRON_HORSE_ARMOR).isEmpty());
		assertTrue(FusionTargets.ingotsFor(Items.DIAMOND_SPEAR).isEmpty());
	}

	@Test
	void vinteESeteItensAceitos() {
		assertEquals(27, FusionTargets.allItems().size());
	}
}
