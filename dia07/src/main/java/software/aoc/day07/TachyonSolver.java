package software.aoc.day07;

/** Context (orquestador): delega el conteo en la Strategy inyectada. */
public class TachyonSolver {
    private final BeamCounterInterface counter;

    public TachyonSolver(BeamCounterInterface counter) {
        this.counter = counter;
    }

    public long solve(TachyonManifoldModel manifold) {
        return counter.count(manifold);
    }
}
