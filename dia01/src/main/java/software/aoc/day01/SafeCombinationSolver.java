package software.aoc.day01;

import java.util.List;

/**
 * Context (orquestador): posee el bucle (crea el dial, recorre las rotaciones,
 * acumula) y delega la regla de cada rotacion en la Strategy inyectada (DIP).
 * Unico con "Solver" en el nombre. Comun a las dos partes.
 */
public class SafeCombinationSolver {
    private final DialCounterInterface counter;

    public SafeCombinationSolver(DialCounterInterface counter) {
        this.counter = counter;
    }

    public int solve(List<RotationVO> rotations) {
        DialModel dial = new DialModel(50);
        int count = 0;
        for (RotationVO rotation : rotations) {
            count += counter.countForRotation(dial, rotation);
        }
        return count;
    }
}
