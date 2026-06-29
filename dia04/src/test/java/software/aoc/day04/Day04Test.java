package software.aoc.day04;

import software.aoc.day04.a.RollCounterPart1;
import software.aoc.day04.b.RollCounterPart2;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Day04Test {

    private long part1(List<String> grid) {
        return new PrintingDepartmentSolver(new RollCounterPart1()).solve(new GridParser().parse(grid));
    }

    private long part2(List<String> grid) {
        return new PrintingDepartmentSolver(new RollCounterPart2()).solve(new GridParser().parse(grid));
    }

    @Test
    @DisplayName("Parte 1: en un bloque 3x3 solo las 4 esquinas son accesibles")
    void parte1Bloque3x3() {
        // Esquinas: 3 vecinos (<4) -> accesibles. Centros de lado: 5. Centro: 8.
        assertEquals(4L, part1(List.of("@@@", "@@@", "@@@")));
    }

    @Test
    @DisplayName("Parte 2: el bloque 3x3 se vacia por rondas (4 + 4 + 1 = 9)")
    void parte2Bloque3x3() {
        assertEquals(9L, part2(List.of("@@@", "@@@", "@@@")));
    }

    @Test
    @DisplayName("Parte 2: varias rondas dejan el centro para el final (cruz = 5)")
    void parte2VariasRondas() {
        assertEquals(5L, part2(List.of(".@.", "@@@", ".@.")));
    }

    @Test
    @DisplayName("Una celda en esquina nunca llega a 4 vecinos: siempre es accesible")
    void esquinaSiempreAccesible() {
        // En un 2x2, cada celda tiene como mucho 3 vecinos: las 4 son accesibles.
        assertEquals(4L, part1(List.of("@@", "@@")));
    }

    @Test
    @DisplayName("CellVO conoce sus 8 vecinos, incluidas las diagonales")
    void vecindadDeCelda() {
        assertEquals(8, new CellVO(5, 5).neighbors().size());
        assertTrue(new CellVO(5, 5).neighbors().contains(new CellVO(4, 4)));
        assertTrue(new CellVO(5, 5).neighbors().contains(new CellVO(6, 6)));
    }
}
