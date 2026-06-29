package software.aoc.day01.a;

import software.aoc.day01.DialCounterInterface;
import software.aoc.day01.DialModel;
import software.aoc.day01.RotationVO;

/**
 * ConcreteStrategy Parte 1: rota y cuenta 1 si el dial acaba en 0.
 * Exclusiva de la Parte 1 (por eso vive en el subpaquete a).
 */
public class DialCounterPart1 implements DialCounterInterface {
    @Override
    public int countForRotation(DialModel dial, RotationVO rotation) {
        dial.rotate(rotation);
        return dial.getPosition() == 0 ? 1 : 0;
    }
}
