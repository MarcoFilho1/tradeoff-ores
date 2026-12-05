package io.github.marcofilho1.tradeoffores.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DurabilityScalingTest {
	private static final double EPS = 1.0e-9;

	@Test
	void zeroContinuaZero() {
		assertEquals(0, DurabilityScaling.scale(0, 2.0, () -> 0.0));
	}

	@Test
	void umVezesDoisDaDois() {
		assertEquals(2, DurabilityScaling.scale(1, 2.0, () -> 0.99));
	}

	@Test
	void parteFracionariaSorteada() {
		assertEquals(2, DurabilityScaling.scale(1, 1.5, () -> 0.4));
		assertEquals(1, DurabilityScaling.scale(1, 1.5, () -> 0.6));
	}

	@Test
	void multiplicadorDaCelerita() {
		assertEquals(2.0, DurabilityScaling.multiplier(OreType.CELERITA, ToolKind.PICKAXE), EPS);
		assertEquals(3.0, DurabilityScaling.multiplier(OreType.CELERITA, ToolKind.HOE), EPS);
		assertEquals(1.0, DurabilityScaling.multiplier(OreType.CELERITA, ToolKind.AXE), EPS);
		assertEquals(1.0, DurabilityScaling.multiplier(OreType.BRASITA, ToolKind.PICKAXE), EPS);
	}
}
