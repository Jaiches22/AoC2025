package software.aoc.day08.a;

import software.aoc.day08.CircuitConnectorModel;
import software.aoc.day08.CircuitMetricInterface;

/** ConcreteStrategy Parte 1: conecta 1000 pares y devuelve el producto de los 3 circuitos mayores. */
public class CircuitMetricPart1 implements CircuitMetricInterface {
    private static final int PAIRS_TO_CONNECT = 1000;

    @Override
    public long compute(CircuitConnectorModel connector) {
        return connector.connectNPairs(PAIRS_TO_CONNECT).topThreeProduct();
    }
}
