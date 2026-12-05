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

	private static final AttackContext BEHIND = new AttackContext(false, true);
	private static final AttackContext FRONT = new AttackContext(false, false);

	@Test
	void espadaDaUmbritaPelasCostasEscalaPelaForca() {
		assertEquals(2.0, DamageRules.multiplier(OreType.UMBRITA, ToolKind.SWORD, BaseTier.NETHERITE, BEHIND), 1e-9);
		assertEquals(1.8, DamageRules.multiplier(OreType.UMBRITA, ToolKind.SWORD, BaseTier.DIAMOND, BEHIND), 1e-9);
		assertEquals(1.5, DamageRules.multiplier(OreType.UMBRITA, ToolKind.SWORD, BaseTier.IRON, BEHIND), 1e-9);
		// No ar e pelas costas: so a regra da Umbrita conta.
		assertEquals(2.0, DamageRules.multiplier(OreType.UMBRITA, ToolKind.SWORD, BaseTier.NETHERITE, new AttackContext(true, true)), 1e-9);
	}

	@Test
	void espadaDaUmbritaDeFrentePerde25PorCentoEmQualquerBase() {
		assertEquals(0.75, DamageRules.multiplier(OreType.UMBRITA, ToolKind.SWORD, BaseTier.NETHERITE, FRONT), 1e-9);
		assertEquals(0.75, DamageRules.multiplier(OreType.UMBRITA, ToolKind.SWORD, BaseTier.IRON, FRONT), 1e-9);
		assertEquals(0.75, DamageRules.multiplier(OreType.UMBRITA, ToolKind.SWORD, BaseTier.IRON, AIR), 1e-9);
	}

	@Test
	void semRegraDevolveUm() {
		assertEquals(1.0, DamageRules.multiplier(OreType.UMBRITA, ToolKind.AXE, BaseTier.NETHERITE, BEHIND), 1e-9);
		assertEquals(1.0, DamageRules.multiplier(OreType.PLUMINITA, ToolKind.AXE, BaseTier.NETHERITE, AIR), 1e-9);
		assertEquals(1.0, DamageRules.multiplier(OreType.PLUMINITA, ToolKind.PICKAXE, BaseTier.NETHERITE, GROUND), 1e-9);
		assertEquals(1.0, DamageRules.multiplier(OreType.CELERITA, ToolKind.SWORD, BaseTier.NETHERITE, AIR), 1e-9);
		assertEquals(1.0, DamageRules.multiplier(OreType.VITALITA, ToolKind.SWORD, BaseTier.NETHERITE, GROUND), 1e-9);
	}
}
