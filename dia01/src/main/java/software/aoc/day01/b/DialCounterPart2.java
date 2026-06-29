package software.aoc.day01.b;

import software.aoc.day01.DialCounterInterface;
import software.aoc.day01.DialModel;
import software.aoc.day01.RotationVO;

/**
 * ConcreteStrategy Parte 2: cuenta los cruces por 0 durante la rotacion.
 * Cuenta ANTES de rotar (la formula usa la posicion de partida).
 * Exclusiva de la Parte 2 (por eso vive en el subpaquete b).
 */
public class DialCounterPart2 implements DialCounterInterface {
    @Override
    public int countForRotation(DialModel dial, RotationVO rotation) {
        int crossings = dial.countZeroCrossings(rotation);
        dial.rotate(rotation);
        return crossings;
    }
}
