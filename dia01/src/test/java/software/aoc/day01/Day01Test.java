package software.aoc.day01;

import software.aoc.day01.a.DialCounterPart1;
import software.aoc.day01.b.DialCounterPart2;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day01Test {

    /** Rotaciones del ejemplo del enunciado (el dial empieza en 50). */
    private List<RotationVO> exampleRotations() {
        RotationParser parser = new RotationParser();
        return Arrays.stream("L68 L30 R48 L5 R60 L55 L1 L99 R14 L82".split(" "))
                .map(parser::parse)
                .toList();
    }

    @Test
    @DisplayName("Parte 1: cuenta cuántas rotaciones acaban en 0 (ejemplo = 3)")
    void part1Example() {
        SafeCombinationSolver solver = new SafeCombinationSolver(new DialCounterPart1());
        assertEquals(3, solver.solve(exampleRotations()));
    }

    @Test
    @DisplayName("Parte 2: cuenta los cruces por 0 (ejemplo = 6)")
    void part2Example() {
        SafeCombinationSolver solver = new SafeCombinationSolver(new DialCounterPart2());
        assertEquals(6, solver.solve(exampleRotations()));
    }

    @Test
    @DisplayName("DialModel: R1000 desde 50 cruza el 0 diez veces")
    void zeroCrossingsBigRotation() {
        DialModel dial = new DialModel(50);
        assertEquals(10, dial.countZeroCrossings(new RotationVO('R', 1000)));
    }

    @Test
    @DisplayName("DialModel: la rotación es circular (módulo 100)")
    void rotationIsCircular() {
        DialModel dial = new DialModel(50);
        dial.rotate(new RotationVO('R', 60));   // 50 -> 110 % 100 = 10
        assertEquals(10, dial.getPosition());
        dial.rotate(new RotationVO('L', 20));   // 10 -> -10 -> 90
        assertEquals(90, dial.getPosition());
    }
}
