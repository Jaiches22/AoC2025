package software.aoc.day08.b;

import software.aoc.day08.CircuitConnectorModel;
import software.aoc.day08.CircuitMetricInterface;

/**
 * ConcreteStrategy Parte 2: conecta hasta unificar todo y devuelve el producto de las X
 * de la ultima fusion. OCP: clase nueva, no se toca la Parte 1.
 */
public class CircuitMetricPart2 implements CircuitMetricInterface {
    @Override
    public long compute(CircuitConnectorModel connector) {
        return connector.connectUntilUnified().xProduct();
    }
}
