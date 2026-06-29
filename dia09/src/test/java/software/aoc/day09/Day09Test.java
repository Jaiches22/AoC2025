package software.aoc.day09;

import software.aoc.day09.a.AreaFinderPart1;
import software.aoc.day09.b.AreaFinderPart2;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Day09Test {
    // Rectángulo 5x4: esquinas (0,0)(4,0)(4,3)(0,3).
    // Área inclusiva: ancho |4-0|+1=5, alto |3-0|+1=4 -> 20. La diagonal opuesta da el máximo.
    private List<RedTileVO> rectangle() {
        return new TileParser().parse(List.of("0,0", "4,0", "4,3", "0,3"));
    }

    @Test @DisplayName("Parte 1: área máxima del rectángulo = 20")
    void part1() {
        assertEquals(20, new TheaterSolver(new AreaFinderPart1()).solve(rectangle()));
    }

    @Test @DisplayName("Parte 2: en un poligono concavo la restriccion reduce el area (Parte 2 = 24 < Parte 1 = 50)")
    void part2Concavo() {
        // Poligono completo del enunciado (forma en zig-zag, concava). El mayor rectangulo
        // sin restriccion (Parte 1) es 50, pero el mayor que cabe solo en rojo/verde es 24.
        List<RedTileVO> poligono = new TileParser().parse(List.of(
                "7,1", "11,1", "11,7", "9,7", "9,5", "2,5", "2,3", "7,3"));
        long parte1 = new TheaterSolver(new AreaFinderPart1()).solve(poligono);
        long parte2 = new TheaterSolver(new AreaFinderPart2()).solve(poligono);
        assertEquals(50, parte1);
        assertEquals(24, parte2);
        assertTrue(parte2 < parte1, "la restriccion rojo/verde debe reducir el area");
    }

    @Test @DisplayName("Parte 1: área inclusiva con el ejemplo del enunciado (2,5)-(11,1) = 50")
    void inclusiveArea() {
        List<RedTileVO> tiles = new TileParser().parse(List.of("2,5", "11,1"));
        assertEquals(50, new TheaterSolver(new AreaFinderPart1()).solve(tiles));
    }
}
