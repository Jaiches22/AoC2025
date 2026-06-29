package software.aoc.day08;

/** Strategy: contrato de metrica. El orquestador depende de esta abstraccion (DIP). */
public interface CircuitMetricInterface {
    long compute(CircuitConnectorModel connector);
}
