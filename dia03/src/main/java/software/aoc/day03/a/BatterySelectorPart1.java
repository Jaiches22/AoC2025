package software.aoc.day03.a;

import software.aoc.day03.BatteryBankModel;
import software.aoc.day03.BatterySelectorInterface;

/** ConcreteStrategy Parte 1: activa 2 baterias. */
public class BatterySelectorPart1 implements BatterySelectorInterface {
    private static final int BATTERIES = 2;

    @Override
    public long maxJoltage(BatteryBankModel bank) {
        return bank.maxJoltage(BATTERIES);
    }
}
