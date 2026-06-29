package software.aoc.day10;

import java.util.List;

/**
 * Orquestador (Context). Recibe las maquinas YA parseadas y suma el minimo de pulsaciones
 * de cada parte, delegando en las dos estrategias inyectadas. El parseo es responsabilidad
 * del MachineParser (lo invoca Main), no del solver.
 */
public final class MachineSolver {

    private final ToggleFinderInterface toggleFinder;
    private final JoltageFinderInterface joltageFinder;

    public MachineSolver(ToggleFinderInterface toggleFinder, JoltageFinderInterface joltageFinder) {
        this.toggleFinder = toggleFinder;
        this.joltageFinder = joltageFinder;
    }

    public long solveToggle(List<ToggleMachineVO> machines) {
        return machines.stream().mapToLong(toggleFinder::solve).sum();
    }

    public long solveJoltage(List<JoltageMachineVO> machines) {
        return machines.stream().mapToLong(joltageFinder::solve).sum();
    }
}
