package io.github.marcofilho1.tradeoffores.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MomentumTrackerTest {
	private static final double EPS = 1.0e-9;

	@Test
	void semQuebraNaoHaBonus() {
		assertEquals(0.0, new MomentumTracker().bonus(0), EPS);
	}

	@Test
	void umaQuebraDaQuatroPorCento() {
		MomentumTracker t = new MomentumTracker();
		t.onBreak(0);
		assertEquals(0.04, t.bonus(0), EPS);
	}

	@Test
	void cincoQuebrasChegamAoTeto() {
		MomentumTracker t = new MomentumTracker();
		for (int i = 0; i < 5; i++) t.onBreak(i);
		assertEquals(0.20, t.bonus(4), EPS);
	}

	@Test
	void seteQuebrasNaoPassamDoTeto() {
		MomentumTracker t = new MomentumTracker();
		for (int i = 0; i < 7; i++) t.onBreak(i);
		assertEquals(0.20, t.bonus(6), EPS);
	}

	@Test
	void passadosSessentaTicksVoltaAZero() {
		MomentumTracker t = new MomentumTracker();
		t.onBreak(0);
		assertEquals(0.0, t.bonus(61), EPS);
	}

	@Test
	void quebraDepoisDoTempoRecomecaDoZero() {
		MomentumTracker t = new MomentumTracker();
		t.onBreak(0);
		t.onBreak(1);
		t.onBreak(100);
		assertEquals(0.04, t.bonus(100), EPS);
	}

	@Test
	void quebrasDentroDeSessentaTicksDaAnteriorAcumulam() {
		MomentumTracker t = new MomentumTracker();
		t.onBreak(0);
		t.onBreak(50);
		t.onBreak(100);
		assertEquals(0.12, t.bonus(100), EPS);
	}

	@Test
	void resetZeraTudo() {
		MomentumTracker t = new MomentumTracker();
		t.onBreak(0);
		t.reset();
		assertEquals(0.0, t.bonus(0), EPS);
	}
}
