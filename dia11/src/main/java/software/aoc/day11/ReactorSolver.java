package software.aoc.day11;

/** Context (orquestador): delega el conteo en la Strategy inyectada (DIP). */
public class ReactorSolver {
    private final PathCounterInterface counter;

    public ReactorSolver(PathCounterInterface counter) {
        this.counter = counter;
    }

    public long solve(String from, String to) {
        return counter.countPaths(from, to);
    }
}
