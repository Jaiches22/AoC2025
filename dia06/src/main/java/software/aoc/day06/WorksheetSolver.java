package software.aoc.day06;

import java.util.List;

/** Context (orquestador): suma el resultado de evaluar todos los problemas de la hoja. */
public class WorksheetSolver {
    private final WorksheetParser parser;
    private final ProblemEvaluator evaluator;

    public WorksheetSolver(WorksheetParser parser, ProblemEvaluator evaluator) {
        this.parser = parser;
        this.evaluator = evaluator;
    }

    public long solve(List<String> lines) {
        return parser.parse(lines).stream()
                .mapToLong(evaluator::evaluate)
                .sum();
    }
}
