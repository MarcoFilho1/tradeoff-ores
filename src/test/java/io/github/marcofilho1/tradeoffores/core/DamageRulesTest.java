package io.github.marcofilho1.tradeoffores.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DamageRulesTest {
	private static final AttackContext AIR = new AttackContext(true, false);
	private static final AttackContext GROUND = new AttackContext(false, false);

	@Test
	void espadaDaPluminitaNoArEscalaPelaForca() {
		assertEquals(1.5, DamageRules.multiplier(OreType.PLUMINITA, ToolKind.SWORD, BaseTier.NETHERITE, AIR), 1e-9);
		assertEquals(1.4, DamageRules.multiplier(OreType.PLUMINITA, ToolKind.SWORD, BaseTier.DIAMOND, AIR), 1e-9);
		assertEquals(1.25, DamageRules.multiplier(OreType.PLUMINITA, ToolKind.SWORD, BaseTier.IRON, AIR), 1e-9);
	}

	@Test
	void espadaDaPluminitaNoChaoPerde15PorCentoEmQualquerBase() {
		assertEquals(0.85, DamageRules.multiplier(OreType.PLUMINITA, ToolKind.SWORD, BaseTier.NETHERITE, GROUND), 1e-9);
		assertEquals(0.85, DamageRules.multiplier(OreType.PLUMINITA, ToolKind.SWORD, BaseTier.IRON, GROUND), 1e-9);
	}

	@Test
	void semRegraDevolveUm() {
		assertEquals(1.0, DamageRules.multiplier(OreType.PLUMINITA, ToolKind.AXE, BaseTier.NETHERITE, AIR), 1e-9);
		assertEquals(1.0, DamageRules.multiplier(OreType.PLUMINITA, ToolKind.PICKAXE, BaseTier.NETHERITE, GROUND), 1e-9);
		assertEquals(1.0, DamageRules.multiplier(OreType.CELERITA, ToolKind.SWORD, BaseTier.NETHERITE, AIR), 1e-9);
		assertEquals(1.0, DamageRules.multiplier(OreType.VITALITA, ToolKind.SWORD, BaseTier.NETHERITE, GROUND), 1e-9);
	}
}
