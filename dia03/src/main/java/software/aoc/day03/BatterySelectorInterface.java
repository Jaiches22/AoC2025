package software.aoc.day03;

/** Strategy: contrato de seleccion. Devuelve el joltage del banco segun la regla de la parte. */
public interface BatterySelectorInterface {
    long maxJoltage(BatteryBankModel bank);
}
