package software.aoc.day05;

/** Strategy: contrato de conteo. El orquestador depende de esta abstraccion (DIP). */
public interface FreshnessCounterInterface {
    long count(PuzzleInputVO input);
}
