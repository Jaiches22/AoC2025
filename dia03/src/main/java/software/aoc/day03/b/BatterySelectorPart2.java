package software.aoc.day03.b;

import software.aoc.day03.BatteryBankModel;
import software.aoc.day03.BatterySelectorInterface;

/** ConcreteStrategy Parte 2: activa 12 baterias. OCP: clase nueva, no se toca la Parte 1. */
public class BatterySelectorPart2 implements BatterySelectorInterface {
    private static final int BATTERIES = 12;

    @Override
    public long maxJoltage(BatteryBankModel bank) {
        return bank.maxJoltage(BATTERIES);
    }
}
