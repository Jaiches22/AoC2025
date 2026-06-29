package software.aoc.day05;

/** Context (orquestador): recibe la Strategy por constructor y le pasa el input. */
public class CafeteriaSolver {
    private final FreshnessCounterInterface counter;

    public CafeteriaSolver(FreshnessCounterInterface counter) {
        this.counter = counter;
    }

    public long solve(PuzzleInputVO input) {
        return counter.count(input);
    }
}
