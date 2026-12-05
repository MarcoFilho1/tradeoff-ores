package io.github.marcofilho1.tradeoffores.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ToolNumbersTest {
	@Test
	void escudoDesligadoPor1MaisAForcaDaBase() {
		assertEquals(1.5, ToolNumbers.shieldDisableMultiplier(BaseTier.IRON), 1e-9);
		assertEquals(1.8, ToolNumbers.shieldDisableMultiplier(BaseTier.DIAMOND), 1e-9);
		assertEquals(2.0, ToolNumbers.shieldDisableMultiplier(BaseTier.NETHERITE), 1e-9);
	}

	@Test
	void numerosDaVitalitaEscalamPelaForca() {
		assertEquals(0.5, ToolNumbers.oreHeal(BaseTier.IRON), 1e-9);
		assertEquals(1.0, ToolNumbers.oreHeal(BaseTier.NETHERITE), 1e-9);
		assertEquals(0.005, ToolNumbers.extraAppleChance(BaseTier.IRON), 1e-9);
		assertEquals(0.01, ToolNumbers.extraAppleChance(BaseTier.NETHERITE), 1e-9);
		assertEquals(0.05, ToolNumbers.extraSeedChance(BaseTier.IRON), 1e-9);
		assertEquals(0.10, ToolNumbers.extraSeedChance(BaseTier.NETHERITE), 1e-9);
		assertEquals(0.015, ToolNumbers.extraSaplingChance(BaseTier.IRON), 1e-9);
		assertEquals(0.03, ToolNumbers.extraSaplingChance(BaseTier.NETHERITE), 1e-9);
		assertEquals(0.25, ToolNumbers.growChance(BaseTier.IRON), 1e-9);
		assertEquals(0.5, ToolNumbers.growChance(BaseTier.NETHERITE), 1e-9);
	}

	@Test
	void divisorDeCavarNoArVai5ElevadoA1MenosAForca() {
		assertEquals(1.0, ToolNumbers.airMiningDivisor(BaseTier.NETHERITE), 1e-9);
		assertEquals(Math.pow(5.0, 0.5), ToolNumbers.airMiningDivisor(BaseTier.IRON), 1e-9);
		assertEquals(Math.pow(5.0, 0.2), ToolNumbers.airMiningDivisor(BaseTier.DIAMOND), 1e-9);
	}

	@Test
	void recargaDaPaE60DivididoPelaForca() {
		assertEquals(120, ToolNumbers.launchCooldownTicks(BaseTier.IRON));
		assertEquals(75, ToolNumbers.launchCooldownTicks(BaseTier.DIAMOND));
		assertEquals(60, ToolNumbers.launchCooldownTicks(BaseTier.NETHERITE));
	}

	@Test
	void numerosDaUmbritaEscalamPelaForca() {
		assertEquals(0.5, ToolNumbers.silentChance(BaseTier.IRON), 1e-9);
		assertEquals(0.8, ToolNumbers.silentChance(BaseTier.DIAMOND), 1e-9);
		assertEquals(1.0, ToolNumbers.silentChance(BaseTier.NETHERITE), 1e-9);
		assertEquals(20, ToolNumbers.blindTicks(BaseTier.IRON));
		assertEquals(32, ToolNumbers.blindTicks(BaseTier.DIAMOND));
		assertEquals(40, ToolNumbers.blindTicks(BaseTier.NETHERITE));
		assertEquals(2, ToolNumbers.darkGrowthRadius(BaseTier.IRON));
		assertEquals(3, ToolNumbers.darkGrowthRadius(BaseTier.DIAMOND));
		assertEquals(4, ToolNumbers.darkGrowthRadius(BaseTier.NETHERITE));
	}
}
