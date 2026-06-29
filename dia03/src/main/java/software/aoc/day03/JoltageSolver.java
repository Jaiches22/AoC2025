package software.aoc.day03;

import java.util.List;

/** Context (orquestador): suma el joltage de todos los bancos segun la Strategy inyectada. */
public class JoltageSolver {
    private final BatterySelectorInterface selector;

    public JoltageSolver(BatterySelectorInterface selector) {
        this.selector = selector;
    }

    public long solve(List<BatteryBankModel> banks) {
        return banks.stream().mapToLong(selector::maxJoltage).sum();
    }
}
