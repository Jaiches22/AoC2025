package software.aoc.day04;

/** Context (orquestador): recibe la Strategy por constructor y le pasa el grid. */
public class PrintingDepartmentSolver {
    private final RollCounterInterface counter;

    public PrintingDepartmentSolver(RollCounterInterface counter) {
        this.counter = counter;
    }

    public long solve(PaperGridModel grid) {
        return counter.count(grid);
    }
}
