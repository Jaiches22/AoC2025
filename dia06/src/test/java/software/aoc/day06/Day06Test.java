package software.aoc.day06;

import software.aoc.day06.a.NumberReaderPart1;
import software.aoc.day06.b.NumberReaderPart2;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day06Test {
    // Hoja de ejemplo: un problema con 123 / 45 / 6 y operador *
    //  Parte 1 (por filas):    123 * 45 * 6   = 33210
    //  Parte 2 (por columnas): 356 * 24 * 1   = 8544
    private List<String> sheet() {
        return List.of("123", " 45", "  6", "*");
    }

    @Test @DisplayName("Parte 1: lectura por filas -> 33210")
    void part1() {
        WorksheetSolver s = new WorksheetSolver(new WorksheetParser(), new ProblemEvaluator(new NumberReaderPart1()));
        assertEquals(33210, s.solve(sheet()));
    }

    @Test @DisplayName("Parte 2: lectura por columnas (der->izq) -> 8544")
    void part2() {
        WorksheetSolver s = new WorksheetSolver(new WorksheetParser(), new ProblemEvaluator(new NumberReaderPart2()));
        assertEquals(8544, s.solve(sheet()));
    }

    @Test @DisplayName("Operation: + suma y * multiplica")
    void operations() {
        assertEquals(6, Operation.fromSymbol('+').apply(List.of(1L, 2L, 3L)));
        assertEquals(24, Operation.fromSymbol('*').apply(List.of(2L, 3L, 4L)));
    }
}
