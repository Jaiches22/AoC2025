package software.aoc.day05;

import software.aoc.day05.a.FreshnessCounterPart1;
import software.aoc.day05.b.FreshnessCounterPart2;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Day05Test {
    private PuzzleInputVO example() {
        return new RangeParser().parse(List.of(
                "3-5", "10-14", "16-20", "12-18", "", "1", "5", "8", "11", "17", "32"));
    }

    @Test @DisplayName("Parte 1: IDs frescos del ejemplo = 3")
    void part1Example() {
        assertEquals(3, new CafeteriaSolver(new FreshnessCounterPart1()).solve(example()));
    }

    @Test @DisplayName("Parte 2: IDs distintos de la unión = 14")
    void part2Example() {
        assertEquals(14, new CafeteriaSolver(new FreshnessCounterPart2()).solve(example()));
    }

    @Test @DisplayName("RangeVO: contains y size")
    void rangeBasics() {
        RangeVO r = new RangeVO(10, 14);
        assertTrue(r.contains(10));
        assertTrue(r.contains(14));
        assertFalse(r.contains(15));
        assertEquals(5, r.size());
    }

    @Test @DisplayName("Parte 2: rangos adyacentes se fusionan (1-3 y 4-6 -> 6 IDs)")
    void adjacentMerge() {
        PuzzleInputVO in = new PuzzleInputVO(List.of(new RangeVO(1, 3), new RangeVO(4, 6)), List.of());
        assertEquals(6, new FreshnessCounterPart2().count(in));
    }
}
