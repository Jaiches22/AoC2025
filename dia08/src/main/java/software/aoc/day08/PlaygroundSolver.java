package software.aoc.day08;

/** Context (orquestador): recibe la metrica por constructor y le pasa el connector. */
public class PlaygroundSolver {
    private final CircuitMetricInterface metric;

    public PlaygroundSolver(CircuitMetricInterface metric) {
        this.metric = metric;
    }

    public long solve(CircuitConnectorModel connector) {
        return metric.compute(connector);
    }
}
