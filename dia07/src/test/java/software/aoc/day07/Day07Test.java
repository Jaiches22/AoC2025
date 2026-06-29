package software.aoc.day07;

import software.aoc.day07.a.BeamCounterPart1;
import software.aoc.day07.b.BeamCounterPart2;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day07Test {
    // .S..   S en (0,1)
    // .^..   splitter (1,1)
    // ^...   splitter (2,0)
    // ....
    // Parte 1: se activan 2 splitters. Parte 2: 3 timelines.
    private TachyonManifoldModel manifold() {
        return new ManifoldParser().parse(List.of(".S..", ".^..", "^...", "...."));
    }

    @Test @DisplayName("Parte 1 (BFS): splitters activados = 2")
    void part1() {
        assertEquals(2, new TachyonSolver(new BeamCounterPart1()).solve(manifold()));
    }

    @Test @DisplayName("Parte 2 (timelines memoizadas) = 3")
    void part2() {
        assertEquals(3, new TachyonSolver(new BeamCounterPart2()).solve(manifold()));
    }

    @Test @DisplayName("Modelo: localiza la fuente y baja al siguiente splitter")
    void modelNavigation() {
        TachyonManifoldModel m = manifold();
        PositionVO s = m.sourcePosition();
        assertEquals(new PositionVO(0, 1), s);
        assertEquals(new PositionVO(1, 1), m.findNextSplitter(s));
    }
}
