package io.github.marcofilho1.tradeoffores.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;

import io.github.marcofilho1.tradeoffores.core.TreeFeller.Pos;

import org.junit.jupiter.api.Test;

class AreaShapeTest {
	private static final Pos C = new Pos(10, 64, 10);

	@Test
	void ferroOlhandoNorteFazLinhaNoEixoX() {
		List<Pos> area = AreaShape.hoeArea(BaseTier.IRON, C, Direction2D.NORTH);
		assertEquals(Set.of(new Pos(9, 64, 10), C, new Pos(11, 64, 10)), Set.copyOf(area));
		assertEquals(3, area.size());
		assertEquals(C, area.get(0));
	}

	@Test
	void ferroOlhandoLesteFazLinhaNoEixoZ() {
		List<Pos> area = AreaShape.hoeArea(BaseTier.IRON, C, Direction2D.EAST);
		assertEquals(Set.of(new Pos(10, 64, 9), C, new Pos(10, 64, 11)), Set.copyOf(area));
	}

	@Test
	void diamanteENetheriteFazem3x3() {
		for (BaseTier tier : List.of(BaseTier.DIAMOND, BaseTier.NETHERITE)) {
			List<Pos> area = AreaShape.hoeArea(tier, C, Direction2D.SOUTH);
			assertEquals(9, Set.copyOf(area).size());
			assertEquals(C, area.get(0));
			for (Pos p : area) {
				assertEquals(64, p.y());
				assertEquals(true, Math.abs(p.x() - 10) <= 1 && Math.abs(p.z() - 10) <= 1);
			}
		}
	}

	@Test
	void faceDeFerroPorCimaFaz3() {
		List<Pos> area = AreaShape.faceArea(BaseTier.IRON, C, AreaShape.Face.UP);
		assertEquals(3, Set.copyOf(area).size());
		assertEquals(C, area.get(0));
		for (Pos p : area) assertEquals(64, p.y());
	}

	@Test
	void faceDeFerroDoLadoFazLinhaHorizontal() {
		List<Pos> area = AreaShape.faceArea(BaseTier.IRON, C, AreaShape.Face.EAST);
		assertEquals(Set.of(new Pos(10, 64, 9), C, new Pos(10, 64, 11)), Set.copyOf(area));
	}

	@Test
	void faceNorteDeNetheriteFaz3x3NoMesmoZ() {
		List<Pos> area = AreaShape.faceArea(BaseTier.NETHERITE, C, AreaShape.Face.NORTH);
		assertEquals(9, Set.copyOf(area).size());
		assertEquals(C, area.get(0));
		for (Pos p : area) {
			assertEquals(10, p.z());
			assertEquals(true, Math.abs(p.x() - 10) <= 1 && Math.abs(p.y() - 64) <= 1);
		}
	}

	@Test
	void faceDeCimaDeDiamanteFaz3x3NoMesmoY() {
		List<Pos> area = AreaShape.faceArea(BaseTier.DIAMOND, C, AreaShape.Face.DOWN);
		assertEquals(9, Set.copyOf(area).size());
		for (Pos p : area) assertEquals(64, p.y());
	}
}
