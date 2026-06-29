package software.aoc.day02;

import software.aoc.day02.a.IdCheckerPart1;
import software.aoc.day02.b.IdCheckerPart2;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Day02Test {
    private List<IdRangeVO> example() {
        return new RangeParser().parse(List.of("11-22,95-115,998-1012"));
    }

    @Test @DisplayName("Parte 1: suma de invalidos del ejemplo = 1142")
    void part1Example() {
        assertEquals(1142, new InvalidIdSolver(new IdCheckerPart1()).solve(example()));
    }

    @Test @DisplayName("Parte 2: suma de invalidos del ejemplo = 2252")
    void part2Example() {
        assertEquals(2252, new InvalidIdSolver(new IdCheckerPart2()).solve(example()));
    }

    @Test @DisplayName("Parte 1: 6464 invalido (dos mitades), 1234 no")
    void part1Rule() {
        IdCheckerPart1 c = new IdCheckerPart1();
        assertTrue(c.isInvalid(6464));
        assertFalse(c.isInvalid(1234));
    }

    @Test @DisplayName("Parte 2: 1111111 invalido (periodo 1), 1234 no")
    void part2Rule() {
        IdCheckerPart2 c = new IdCheckerPart2();
        assertTrue(c.isInvalid(1111111L));
        assertFalse(c.isInvalid(1234));
    }
}
