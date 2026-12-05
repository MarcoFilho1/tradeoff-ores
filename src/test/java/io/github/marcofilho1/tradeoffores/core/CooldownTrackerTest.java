package io.github.marcofilho1.tradeoffores.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CooldownTrackerTest {
	@Test
	void firstUseIsAllowed() {
		assertTrue(new CooldownTracker(2400).tryUse(0));
	}

	@Test
	void blockedDuringCooldownAndAllowedAfter() {
		CooldownTracker tracker = new CooldownTracker(2400);
		assertTrue(tracker.tryUse(0));
		assertFalse(tracker.tryUse(100));
		assertFalse(tracker.tryUse(2399));
		assertTrue(tracker.tryUse(2400));
	}

	@Test
	void blockedUseDoesNotRestartCooldown() {
		CooldownTracker tracker = new CooldownTracker(100);
		assertTrue(tracker.tryUse(50));
		assertFalse(tracker.tryUse(120));
		assertTrue(tracker.tryUse(150));
	}

	@Test
	void firstUseAtAnyTickIsAllowed() {
		assertTrue(new CooldownTracker(2400).tryUse(5));
	}
}
