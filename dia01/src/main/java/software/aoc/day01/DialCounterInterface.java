package software.aoc.day01;

/**
 * Strategy: contrato de conteo por rotacion. El orquestador depende de esta
 * abstraccion, no de una implementacion (DIP). Comun a las dos partes.
 */
public interface DialCounterInterface {
    int countForRotation(DialModel dial, RotationVO rotation);
}
