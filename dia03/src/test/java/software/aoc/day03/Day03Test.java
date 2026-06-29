package software.aoc.day03;

import software.aoc.day03.a.BatterySelectorPart1;
import software.aoc.day03.b.BatterySelectorPart2;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day03Test {
    private List<BatteryBankModel> example() {
        return new BankParser().parse(List.of(
                "987654321111111", "811111111111119", "234234234234278", "818181911112111"));
    }

    @Test @DisplayName("Parte 1: suma del ejemplo = 357")
    void part1Example() {
        assertEquals(357, new JoltageSolver(new BatterySelectorPart1()).solve(example()));
    }

    @Test @DisplayName("Parte 2: suma del ejemplo con K=12 = 3121910778619")
    void part2Example() {
        assertEquals(3121910778619L, new JoltageSolver(new BatterySelectorPart2()).solve(example()));
    }

    @Test @DisplayName("Greedy: 987654321111111 con K=2 -> 98")
    void greedyTwo() {
        assertEquals(98, new BatteryBankModel("987654321111111").maxJoltage(2));
    }

    @Test @DisplayName("Greedy: 818181911112111 con K=2 -> 92 (la 9 deja solo dígitos pequeños)")
    void greedyTrap() {
        assertEquals(92, new BatteryBankModel("818181911112111").maxJoltage(2));
    }

    @Test @DisplayName("Greedy: primeros 3 mayores conservando orden")
    void greedyThree() {
        assertEquals(987, new BatteryBankModel("987654321111111").maxJoltage(3));
    }
}
