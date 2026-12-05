package io.github.marcofilho1.tradeoffores.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.github.marcofilho1.tradeoffores.core.TreeFeller.Pos;

import org.junit.jupiter.api.Test;

class TreeFellerTest {
	/** Tronco vertical de n blocos a partir de (0,0,0). */
	private static Set<Pos> trunk(int n) {
		Set<Pos> logs = new HashSet<>();
		for (int y = 0; y < n; y++) logs.add(new Pos(0, y, 0));
		return logs;
	}

	@Test
	void arvoreDeCincoTroncosComFolhas() {
		Set<Pos> logs = trunk(5);
		Set<Pos> leaves = Set.of(new Pos(1, 4, 0), new Pos(-1, 4, 0), new Pos(0, 5, 0));
		List<Pos> found = TreeFeller.collect(new Pos(0, 0, 0), logs::contains, leaves::contains, 8);
		assertEquals(5, found.size());
		assertTrue(logs.containsAll(found));
		assertEquals(new Pos(0, 0, 0), found.get(0));
	}

	@Test
	void dezTroncosComMaximoOito() {
		Set<Pos> logs = trunk(10);
		Set<Pos> leaves = Set.of(new Pos(0, 10, 0));
		List<Pos> found = TreeFeller.collect(new Pos(0, 0, 0), logs::contains, leaves::contains, 8);
		assertEquals(8, found.size());
		// Os mais proximos do ponto de partida vem primeiro.
		for (int y = 0; y < 8; y++) assertTrue(found.contains(new Pos(0, y, 0)));
	}

	@Test
	void troncosDiagonaisContam() {
		Set<Pos> logs = Set.of(new Pos(0, 0, 0), new Pos(1, 1, 1), new Pos(2, 2, 2));
		Set<Pos> leaves = Set.of(new Pos(2, 3, 2));
		assertEquals(3, TreeFeller.collect(new Pos(0, 0, 0), logs::contains, leaves::contains, 8).size());
	}

	@Test
	void paredeSemFolhasDevolveVazio() {
		Set<Pos> logs = new HashSet<>();
		for (int x = 0; x < 3; x++) for (int y = 0; y < 2; y++) logs.add(new Pos(x, y, 0));
		assertEquals(6, logs.size());
		assertTrue(TreeFeller.collect(new Pos(0, 0, 0), logs::contains, p -> false, 8).isEmpty());
	}

	@Test
	void folhasPersistentesNaoContam() {
		Set<Pos> logs = trunk(5);
		// Folha -> persistent. Todas foram colocadas pelo jogador (persistent=true).
		java.util.Map<Pos, Boolean> leaves = java.util.Map.of(new Pos(1, 4, 0), true, new Pos(0, 5, 0), true);
		java.util.function.Predicate<Pos> isNaturalLeaf = p -> leaves.containsKey(p) && !leaves.get(p);
		assertTrue(TreeFeller.collect(new Pos(0, 0, 0), logs::contains, isNaturalLeaf, 8).isEmpty());
	}

	@Test
	void naoPegaTroncosAoLadoNaMesmaAltura() {
		// Tronco com folhas e um tronco solto ao lado, na mesma altura do ponto de partida.
		Set<Pos> logs = new HashSet<>(trunk(5));
		logs.add(new Pos(1, 0, 0));
		Set<Pos> leaves = Set.of(new Pos(0, 5, 0));
		List<Pos> found = TreeFeller.collect(new Pos(0, 0, 0), logs::contains, leaves::contains, 8);
		assertEquals(5, found.size());
		assertTrue(!found.contains(new Pos(1, 0, 0)));
	}

	@Test
	void naoPegaTroncosAbaixoDoPontoDePartida() {
		Set<Pos> logs = trunk(6);
		Set<Pos> leaves = Set.of(new Pos(0, 6, 0));
		List<Pos> found = TreeFeller.collect(new Pos(0, 2, 0), logs::contains, leaves::contains, 8);
		assertEquals(4, found.size());
		for (Pos p : found) assertTrue(p.y() >= 2);
	}

	@Test
	void paredeEncostadaNaArvoreNaoCai() {
		// Arvore em (0, 0..5, 0) com folhas no topo; parede de 2 de altura em z = 1, x = 1..3,
		// encostada na diagonal do tronco. Cortar a ponta longe da arvore nao acha folha.
		Set<Pos> logs = new HashSet<>(trunk(6));
		for (int x = 1; x <= 3; x++) for (int y = 0; y < 2; y++) logs.add(new Pos(x, y, 1));
		Set<Pos> leaves = Set.of(new Pos(0, 6, 0), new Pos(1, 5, 0));
		assertTrue(TreeFeller.collect(new Pos(3, 0, 1), logs::contains, leaves::contains, 8).isEmpty());
	}

	@Test
	void carvalhoAltoCaiDaBase() {
		// 20 troncos com folhas so no topo: a busca para cima chega as folhas.
		Set<Pos> logs = trunk(20);
		Set<Pos> leaves = Set.of(new Pos(0, 20, 0));
		assertEquals(8, TreeFeller.collect(new Pos(0, 0, 0), logs::contains, leaves::contains, 8).size());
	}

	@Test
	void maximoPorBase() {
		assertEquals(4, TreeFeller.maxLogs(BaseTier.IRON));
		assertEquals(6, TreeFeller.maxLogs(BaseTier.DIAMOND));
		assertEquals(8, TreeFeller.maxLogs(BaseTier.NETHERITE));
	}
}
