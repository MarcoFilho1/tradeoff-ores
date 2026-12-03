package io.github.marcofilho1.tradeoffores;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SmokeTest {
	@Test
	void modIdIsStable() {
		assertEquals("tradeoff_ores", TradeoffOres.MOD_ID);
	}

	@Test
	void idBuildsNamespacedIdentifier() {
		assertEquals("tradeoff_ores:x", TradeoffOres.id("x").toString());
	}
}
