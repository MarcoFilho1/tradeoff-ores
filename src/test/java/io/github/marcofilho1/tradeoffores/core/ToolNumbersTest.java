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
}
