package software.aoc.day12;

/** Context (orquestador): cuenta las regiones viables delegando en el checker inyectado. */
public class FarmSolver {
    private final FeasibilityCheckerInterface checker;

    public FarmSolver(FeasibilityCheckerInterface checker) {
        this.checker = checker;
    }

    public long countFeasibleRegions(PuzzleInputVO input) {
        return input.regions().stream()
                .filter(region -> checker.canFitAllPresents(region, input.shapes()))
                .count();
    }
}
