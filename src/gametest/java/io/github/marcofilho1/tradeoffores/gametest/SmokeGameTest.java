package io.github.marcofilho1.tradeoffores.gametest;

import net.minecraft.gametest.framework.GameTestHelper;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

public class SmokeGameTest {
	@GameTest
	public void smoke(GameTestHelper helper) {
		helper.succeed();
	}
}
